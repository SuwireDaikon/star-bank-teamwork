package com.credit.recommendations.main.service;

import com.credit.recommendations.main.model.*;
import com.credit.recommendations.main.model.dto.controller.ProductDto;
import com.credit.recommendations.main.model.dto.controller.Stats;
import com.credit.recommendations.main.model.dto.repository.UserIdsNamesInformation;
import com.credit.recommendations.main.model.enums.QueryTypes;
import com.credit.recommendations.main.repository.ProductRecommendationRepository;
import com.credit.recommendations.main.repository.StatRepository;
import com.credit.recommendations.main.service.rule.set.RecommendationRuleSet;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final List<RecommendationRuleSet> recommendationRuleSet;
    private final ProductRecommendationRepository productRecommendationRepository;
    private final Cache<Boolean, List<ProductRecommendation>> cacheForProductRecommendationGetAll = Caffeine.newBuilder().build();
    private final StatRepository statRepository;
    private final UserInformationService userInformationService;

    public RecommendationService(List<RecommendationRuleSet> recommendationRuleSet
            , ProductRecommendationRepository productRecommendationRepository
            , StatRepository statRepository
            , UserInformationService userInformationService
    ) {
        this.recommendationRuleSet = recommendationRuleSet;
        this.userInformationService = userInformationService;
        this.productRecommendationRepository = productRecommendationRepository;
        this.statRepository = statRepository;
    }

    public Set<ProductDto> getUserRecommendationsDto(UUID userId) {

        TransactionsInformation transactionsInformation = userInformationService.getTransactionInformation(userId);

        Set<ProductDto> productsDtoSetFirst = recommendationRuleSet.stream()
                .map(r -> r.checkRecommendationByTransactionsInformation(transactionsInformation))
                .flatMap(Optional::stream)
                .collect(Collectors.toSet());

        //поиск по правилам рекомендаций из базы данных PostgreSQL
        //Сохранение подходящих рекомендаций и их id для счетчика
        List<Long> correctIds = new ArrayList<>();
        Set<ProductDto> productsDtoSetSecond = new HashSet<>();
        this.getAllProductRecommendationsCached().stream()
                .filter(p -> p.getRecommendationRules().stream().allMatch(r -> r.check(transactionsInformation)))
                .forEach(p -> {
                    correctIds.add(p.getId());
                    productsDtoSetSecond.add(p.toDto());
                });
        statRepository.updateCounters(correctIds.stream().sorted().toArray(Long[]::new));
        productsDtoSetFirst.addAll(productsDtoSetSecond);
        return productsDtoSetFirst;
    }

    /**
     * Требует html разметки
     */
    public String getTextHtmlRecommendationsByUsername(String username) {
        //Проверка на наличие только 1 человека под username, если не 1, то не найден
        Set<UserIdsNamesInformation> usersIdsNamesInformation = userInformationService.getUserSummariesByUsername(username);
        if (usersIdsNamesInformation.size() != 1) {
            return "Пользователь не найден";
        }
        UserIdsNamesInformation oneUser = usersIdsNamesInformation.stream().findFirst().get();
        Set<ProductDto> products = this.getUserRecommendationsDto(oneUser.userId());

        //Если продуктов для пользователя не нашлось.
        if (products.isEmpty()) {
            return "Рекомендации не найдены для данного пользователя";
        }

        //Примерный вид всего текста. <b> это жирная разметка.
        /*

        Здравствуйте <b>Имя Фамилия</b>
        Новые продукты для вас:

           <b>ИмяПродукта<b>:
        Описание продукта очень длинное
        на много символов, обычным текстом


        След продукт
         ...  Максимум 3500 символов, может быть меньше

       */

        //Замена html в имени и фамилии
        StringBuilder stringBuilder = new StringBuilder()
                .append("Здравствуйте <b>")
                .append(replaceHtml(oneUser.firstName()))
                .append(" ")
                .append(replaceHtml(oneUser.LastName()))
                .append("</b>\n")
                .append("Новые продукты для вас:\n\n");

        String separator = "\n\n\n";
        int counter = 0;
        for (ProductDto productDto : products) {
            counter++;

            //Замена html символов в имени и описании
            StringBuilder stringToAdd = new StringBuilder()
                    .append("<b>")
                    .append(replaceHtml(productDto.name()))
                    .append("</b>:\n")
                    .append(replaceHtml(productDto.description()));


            //Для того чтобы в конце не было разделителя
            if (counter != products.size()) {
                stringToAdd.append(separator);
            }
            //Если больше 3.5к символов, то прекращает - лимит телеграмма
            if (stringBuilder.length() + stringToAdd.length() > 3500) {
                break;
            }
            stringBuilder.append(stringToAdd);
        }
        return stringBuilder.toString();
    }

    private static String replaceHtml(String string) {
        return string.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }


    /**
     * На данный момент валидация только по предотвращению ошибок 500
     * Не предотвращает логические ошибки по типу несуществующих типов продуктов, транзакций
     * и другие похожие ошибки, которые делают правила бессмысленными,
     * но не блокируют проверку остальных правил из-за выброса исключения
     */
    @Transactional
    public ProductRecommendation validateAndSaveRecommendation(@NonNull ProductRecommendation productRecommendation) {

        Set<Rule> rules = productRecommendation.getRecommendationRules();
        UUID productId = productRecommendation.getProductId();
        String productText = productRecommendation.getProductText();
        String productName = productRecommendation.getProductName();

        //Проверка на соответствия полей рекомендации продукта
        if (productName == null || productName.isBlank()
                || productId == null
                || productText == null || productText.isBlank()
                || rules == null || rules.contains(null)
        ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, """
                    Требуемые условия полей рекомендации продукта -
                      "product_name": String-NotBlank,
                      "product_id": UUID-NotNull,
                      "product_text": String-NotBlank,
                      "rule": []-NotNull, containsOnly(Rule-NotNull)
                    """);
        }

        //Проверка правил на выполнимость
        for (Rule rule : rules) {
            List<String> arguments = rule.getArguments();
            QueryTypes query = rule.getQuery();

            if (query == null
                    || arguments == null || arguments.stream().anyMatch(s -> s == null || s.isBlank())
            ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, """
                        Требуемые условия полей правила -
                          "query": QueryTypes-NotNull,
                          "arguments": []-NotNull, containsOnly(String-NotBlank),
                          "negate": (Примитив)-boolean
                        """);
            }
            //Проверка количества аргументов для правила
            if (arguments.size() != query.getArgumentsListSize()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество аргументов неверное для правила типа " + query.name() + " требуется " + query.getArgumentsListSize());
            }
            //1 - проверяется TRANSACTION_SUM_COMPARE
            //- наличие оператора сравнения в мапе сравнения в классе Rule
            //- возможность преобразовать строку в число
            if (query == QueryTypes.TRANSACTION_SUM_COMPARE) {

                //1.1
                if (Rule.isUnsupportedOperatorInCompareMap(arguments.get(2))) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не распознан оператор сравнения в аргументах, аргумент 3 - " + arguments.get(2));
                }
                //1.2
                try {
                    Integer.parseInt(arguments.get(3));
                } catch (NumberFormatException e) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Невозможность преобразовать аргумент в число, аргумент 4 - " + arguments.get(3));
                }
            }
            //2 - проверяется TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW по возможности применить оператор сравнения
            else if (query == QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW
                    && Rule.isUnsupportedOperatorInCompareMap(arguments.get(1))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не распознан оператор сравнения в аргументах, аргумент 2 - " + arguments.get(1));
            }
            //Присваивание рекомендации продукта правилу
            rule.setProductRecommendation(productRecommendation);
        }

        //Сохранение
        ProductRecommendation saved = productRecommendationRepository.save(productRecommendation);
        //Внесение в таблицу stats
        statRepository.save(new Stat(saved));
        //После транзакции - очистка кеша из БД
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                clearProductRecommendationCache();
            }
        });
        return saved;
    }

    public List<ProductRecommendation> getAllProductRecommendationsCached() {
        return cacheForProductRecommendationGetAll.get(true, booleanWrapper -> productRecommendationRepository.findAll());
    }

    @Transactional
    public void deleteById(long id) {
        //Удаление -> сброс кеша после транзакции
        productRecommendationRepository.deleteById(id);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                clearProductRecommendationCache();
            }
        });
    }

    public Stats getProductRecommendationStats() {
        return new Stats(statRepository.findAll());
    }


    public void clearAllCaches() {
        clearProductRecommendationCache();
    }
    public void clearProductRecommendationCache() {
        cacheForProductRecommendationGetAll.invalidateAll();
    }

}
