package com.credit.recommendations.main.model;

import com.credit.recommendations.main.model.enums.QueryTypes;
import com.credit.recommendations.main.model.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;


import static com.credit.recommendations.main.model.enums.QueryTypes.*;

@Entity
public class Rule {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @JsonIgnore
    private long id;

    @Enumerated(EnumType.STRING)//Указывает, что должно храниться как string в БД
    private QueryTypes query;

    @JdbcTypeCode(SqlTypes.ARRAY) //указывает не создавать отдельную таблицу для массива, а в одну ячейку все строки, также гарантирует порядок элементов
    @Column(columnDefinition = "text[]")
    private List<String> arguments;
    private boolean negate;

    @JsonIgnore//для предотвращения попадания продукта рекомендации в json ответ в числе полей правила
    @ManyToOne(fetch = FetchType.LAZY) //При запросе правила из таблицы, она не будет подтягивать продукт рекомендации вместе с правилом fetch = FetchType.LAZY
    @JoinColumn(name = "product_recommendation_id", nullable = false)
    private ProductRecommendation productRecommendation;

    private static final Map<QueryTypes, BiFunction<TransactionsInformation, List<String>, Boolean>> functionMap = Map.of(
            //Список запрос (query) -> используемая функция
            USER_OF, Rule::checkUserOf
            , ACTIVE_USER_OF, Rule::checkActiveUserOf
            , TRANSACTION_SUM_COMPARE, Rule::compareTransactionSums
            , TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW, Rule::compareSumsDepositWithdraw
    );


    private static final Map<String, BiFunction<Integer, Integer, Boolean>> compareByStringOperatorMap = Map.of(
            ">", (a, b) -> a > b
            , "<", (a, b) -> a < b
            , "=", (a, b) -> a.intValue() == b.intValue()
            , ">=", (a, b) -> a >= b
            , "<=", (a, b) -> a <= b
    );
    public static boolean isUnsupportedOperatorInCompareMap(String operator){
        return !compareByStringOperatorMap.containsKey(operator);
    }

    //Основной метод, который дает boolean верно ли правило для юзера. Вызывает мапу, где в зависимости от query (ключа) выбирает подходящую статичную функцию для данного правила.
    //negate при true меняет ответ на противоположный; ^ это XOR исключающее ИЛИ: 1^1 = 0, 1^0 = 1, 0^1 = 1, 0^0 = 0
    public boolean check(TransactionsInformation transactionsInformation) {
        return functionMap.get(query).apply(transactionsInformation, arguments) ^ negate;
    }

    /**
     * Является пользователем продукта — USER_OF<br>
     * Этот запрос проверяет, является ли пользователь, для которого ведется поиск рекомендаций, пользователем продукта X, где X — это первый аргумент запроса.<br>
     * Напомним, что пользователь продукта X — этот пользователь, у которого есть хотя бы одна транзакция по продуктам данного типа X.
     */
    private static boolean checkUserOf(TransactionsInformation transactionsInformation, List<String> args) {
        String productType = args.getFirst();
        return transactionsInformation.isUsedProductType(productType);
    }

    /**
     * Является активным пользователем продукта — ACTIVE_USER_OF<br>
     * Этот запрос проверяет, является ли пользователь, для которого ведется поиск рекомендаций, активным пользователем продукта X, где X — это первый аргумент запроса.<br>
     * Активный пользователь продукта X — это пользователь, у которого есть хотя бы пять транзакций по продуктам данного типа X.
     */
    private static boolean checkActiveUserOf(TransactionsInformation transactionsInformation, List<String> args) {
        String productType = args.getFirst();
        return transactionsInformation.getTotalTransactionsCountByProductType(productType) >= 5;
    }

    /**
     * Этот запрос сравнивает сумму всех транзакций типа Y по продуктам типа X с некоторой константой C.<br>
     * Где X — первый аргумент запроса, Y — второй аргумент запроса, а C — четвертый аргумент запроса.<br>
     * Сама операция сравнения — O — может быть одной из пяти операций:<br>
     * > — сумма строго больше числа C.<br>
     * < — сумма строго меньше числа C.<br>
     * = — сумма строго равна числу C.<br>
     * >= — сумма больше или равна числу C.<br>
     * <= — сумма меньше или равна числу C.
     */
    private static boolean compareTransactionSums(TransactionsInformation transactionsInformation, List<String> args) {
        String productType = args.get(0);
        String transactionType = args.get(1);
        String operator = args.get(2);
        int constantNumber = Integer.parseInt(args.get(3));

        return compareByStringOperatorMap.get(operator).apply(transactionsInformation.getSum(productType, transactionType), constantNumber);
    }

    /**
     * Этот запрос сравнивает сумму всех транзакций типа DEPOSIT с суммой всех транзакций типа WITHDRAW по продукту X.<br>
     * Где X — первый аргумент запроса, а операция сравнения — второй аргумент запроса.
     */
    private static boolean compareSumsDepositWithdraw(TransactionsInformation transactionsInformation, List<String> args) {
        String productType = args.get(0);
        String operator = args.get(1);
        return compareByStringOperatorMap.get(operator).apply
                (
                        transactionsInformation.getSum(productType, TransactionType.DEPOSIT.name()),
                        transactionsInformation.getSum(productType, TransactionType.WITHDRAW.name())
                );
    }

    public QueryTypes getQuery() {
        return query;
    }

    public List<String> getArguments() {
        return arguments;
    }

    public Boolean getNegate() {
        return negate;
    }

    public ProductRecommendation getProductRecommendation() {
        return productRecommendation;
    }


    public void setQuery(QueryTypes query) {
        this.query = query;
    }

    public void setArguments(List<String> arguments) {
        this.arguments = arguments;
    }

    public void setNegate(Boolean negate) {
        this.negate = negate;
    }

    public void setProductRecommendation(ProductRecommendation productRecommendation) {
        this.productRecommendation = productRecommendation;
    }

    //Сравнение по всем полям кроме id, если логика - правила совпадают. Сравнение по продукту невозможно fetch = FetchType.LAZY
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Rule rule = (Rule) o;
        return query == rule.query && Objects.equals(arguments, rule.arguments) && Objects.equals(negate, rule.negate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(query, arguments, negate);
    }
}
