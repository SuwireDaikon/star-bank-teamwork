package com.credit.recommendations.main.service;

import com.credit.recommendations.main.model.ProductRecommendation;
import com.credit.recommendations.main.model.Rule;
import com.credit.recommendations.main.model.UserInformation;
import com.credit.recommendations.main.model.dto.controller.ProductDto;
import com.credit.recommendations.main.model.dto.controller.UserRecommendationsDto;
import com.credit.recommendations.main.repository.ProductRecommendationRepository;
import com.credit.recommendations.main.repository.RecommendationsRepository;
import com.credit.recommendations.main.service.rule.set.RecommendationRuleSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    private RecommendationService service;

    @Mock
    private RecommendationsRepository recommendationsRepository;

    @Mock
    private ProductRecommendationRepository productRecommendationRepository;

    @Mock
    private RecommendationRuleSet ruleSet1;

    @Mock
    private RecommendationRuleSet ruleSet2;

    @BeforeEach
    void setUp() {
        service = new RecommendationService(
                List.of(ruleSet1, ruleSet2),
                recommendationsRepository,
                productRecommendationRepository
        );
    }

    // ==================== getUserRecommendationsDTO ====================

    @Nested
    @DisplayName("getUserRecommendationsDTO")
    class GetUserRecommendationsDTO {

        @Test
        @DisplayName("Объединение статических правил и динамических из БД")
        void staticRulesAndDbRulesCombined() {
            UUID userId = UUID.randomUUID();

            // Статическое правило 1 возвращает рекомендацию, правило 2 — нет
            when(ruleSet1.checkRecommendationByUserInformation(any())).thenReturn(
                    Optional.of(new ProductDto("Top Saving", UUID.randomUUID(), "desc")));
            when(ruleSet2.checkRecommendationByUserInformation(any())).thenReturn(Optional.empty());

            // Динамическое правило из БД возвращает рекомендацию
            ProductRecommendation dbRec = mock(ProductRecommendation.class);
            when(dbRec.getRecommendationRules()).thenReturn(Set.of(mock(Rule.class)));
            when(dbRec.toDto()).thenReturn(new ProductDto("DB Rec", UUID.randomUUID(), "db text"));
            when(productRecommendationRepository.findAll()).thenReturn(List.of(dbRec));

            // Rule.check вернёт true — правило сработает
            when(dbRec.getRecommendationRules().iterator().next().check(any())).thenReturn(true);

            UserRecommendationsDto result = service.getUserRecommendationsDTO(userId);

            assertThat(result.userId()).isEqualTo(userId);
            assertThat(result.recommendations()).hasSize(2);
            assertThat(result.recommendations())
                    .extracting(ProductDto::name)
                    .containsExactlyInAnyOrder("Top Saving", "DB Rec");

            verify(recommendationsRepository).getUserTransactionsInformationSum(userId);
            verify(ruleSet1).checkRecommendationByUserInformation(any());
            verify(ruleSet2).checkRecommendationByUserInformation(any());
            verify(productRecommendationRepository).findAll();
        }

        @Test
        @DisplayName("Ни одно правило не подошло, БД пуста — пустой набор без исключений")
        void noRulesMatchAndDbEmpty() {
            UUID userId = UUID.randomUUID();

            when(ruleSet1.checkRecommendationByUserInformation(any())).thenReturn(Optional.empty());
            when(ruleSet2.checkRecommendationByUserInformation(any())).thenReturn(Optional.empty());
            when(productRecommendationRepository.findAll()).thenReturn(Collections.emptyList());

            UserRecommendationsDto result = service.getUserRecommendationsDTO(userId);

            assertThat(result.userId()).isEqualTo(userId);
            assertThat(result.recommendations()).isEmpty();

            verify(recommendationsRepository).getUserTransactionsInformationSum(userId);
            verify(ruleSet1).checkRecommendationByUserInformation(any());
            verify(ruleSet2).checkRecommendationByUserInformation(any());
            verify(productRecommendationRepository).findAll();
        }

        @Test
        @DisplayName("Динамическое правило с пустым списком rules — allMatch возвращает true (vacuous truth)")
        void emptyRulesListAllMatchVacuousTruth() {
            UUID userId = UUID.randomUUID();

            when(ruleSet1.checkRecommendationByUserInformation(any())).thenReturn(Optional.empty());
            when(ruleSet2.checkRecommendationByUserInformation(any())).thenReturn(Optional.empty());

            // Пустой Set<Rule> → stream().allMatch(...) возвращает true (vacuous truth)
            // Это значит, что ProductRecommendation с пустым списком правил
            // будет включён в рекомендации — потенциальный баг в бизнес-логике.
            ProductRecommendation emptyRec = mock(ProductRecommendation.class);
            when(emptyRec.getRecommendationRules()).thenReturn(Collections.emptySet());
            when(emptyRec.toDto()).thenReturn(new ProductDto("Empty Rules", UUID.randomUUID(), "empty"));
            when(productRecommendationRepository.findAll()).thenReturn(List.of(emptyRec));

            UserRecommendationsDto result = service.getUserRecommendationsDTO(userId);

            // allMatch на пустом stream возвращает true → рекомендация включена
            assertThat(result.userId()).isEqualTo(userId);
            assertThat(result.recommendations()).hasSize(1);
            assertThat(result.recommendations()).anySatisfy(dto -> assertThat(dto.name()).isEqualTo("Empty Rules"));
        }

        @Test
        @DisplayName("Нет дублей при совпадении ProductDto из правил и БД")
        void noDuplicatesWhenProductDtoMatches() {
            UUID userId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();

            ProductDto sameDto = new ProductDto("Same", productId, "same text");

            when(ruleSet1.checkRecommendationByUserInformation(any())).thenReturn(Optional.of(sameDto));
            when(ruleSet2.checkRecommendationByUserInformation(any())).thenReturn(Optional.empty());

            ProductRecommendation dbRec = mock(ProductRecommendation.class);
            when(dbRec.getRecommendationRules()).thenReturn(Set.of(mock(Rule.class)));
            when(dbRec.toDto()).thenReturn(new ProductDto("Same", productId, "same text"));
            when(productRecommendationRepository.findAll()).thenReturn(List.of(dbRec));
            when(dbRec.getRecommendationRules().iterator().next().check(any())).thenReturn(true);

            UserRecommendationsDto result = service.getUserRecommendationsDTO(userId);

            // Collectors.toSet() убирает дубликаты
            assertThat(result.recommendations()).hasSize(1);
            assertThat(result.recommendations()).anySatisfy(dto -> assertThat(dto.name()).isEqualTo("Same"));
        }

        @Test
        @DisplayName("userId корректно передаётся в UserInformation")
        void userIdPassedToUserInformation() {
            UUID userId = UUID.randomUUID();

            when(ruleSet1.checkRecommendationByUserInformation(any())).thenReturn(Optional.empty());
            when(ruleSet2.checkRecommendationByUserInformation(any())).thenReturn(Optional.empty());
            when(productRecommendationRepository.findAll()).thenReturn(Collections.emptyList());

            service.getUserRecommendationsDTO(userId);

            // Проверяем, что repository был вызван с правильным userId
            verify(recommendationsRepository).getUserTransactionsInformationSum(userId);
        }

        @Test
        @DisplayName("Все статические правила возвращают рекомендации, БД возвращает те же")
        void allStaticRulesReturnRecommendations() {
            UUID userId = UUID.randomUUID();

            ProductDto dto1 = new ProductDto("Rule 1", UUID.randomUUID(), "text1");
            ProductDto dto2 = new ProductDto("Rule 2", UUID.randomUUID(), "text2");

            when(ruleSet1.checkRecommendationByUserInformation(any())).thenReturn(Optional.of(dto1));
            when(ruleSet2.checkRecommendationByUserInformation(any())).thenReturn(Optional.of(dto2));

            ProductRecommendation dbRec = mock(ProductRecommendation.class);
            when(dbRec.getRecommendationRules()).thenReturn(Set.of(mock(Rule.class)));
            when(dbRec.toDto()).thenReturn(new ProductDto("DB", UUID.randomUUID(), "db"));
            when(productRecommendationRepository.findAll()).thenReturn(List.of(dbRec));
            when(dbRec.getRecommendationRules().iterator().next().check(any())).thenReturn(true);

            UserRecommendationsDto result = service.getUserRecommendationsDTO(userId);

            assertThat(result.recommendations()).hasSize(3);
        }
    }

    // ==================== saveRecommendation ====================

    @Nested
    @DisplayName("saveRecommendation")
    class SaveRecommendation {

        @Test
        @DisplayName("Каждому правилу проставляется ссылка на продукт и вызывается save")
        void setsProductRecommendationAndCallsSave() {
            ProductRecommendation productRec = new ProductRecommendation();
            Rule rule1 = mock(Rule.class);
            Rule rule2 = mock(Rule.class);

            productRec.setRecommendationRules(new HashSet<>(List.of(rule1, rule2)));

            when(productRecommendationRepository.save(any())).thenReturn(productRec);

            ProductRecommendation result = service.saveRecommendation(productRec);

            // Проверяем, что каждому правилу был установлен productRecommendation
            verify(rule1).setProductRecommendation(productRec);
            verify(rule2).setProductRecommendation(productRec);

            // Проверяем, что save был вызван один раз
            verify(productRecommendationRepository).save(productRec);

            assertThat(result).isEqualTo(productRec);
        }

        @Test
        @DisplayName("Пустой список правил — save вызывается без setProductRecommendation")
        void emptyRulesList() {
            ProductRecommendation productRec = new ProductRecommendation();
            productRec.setRecommendationRules(new HashSet<>());

            when(productRecommendationRepository.save(any())).thenReturn(productRec);

            ProductRecommendation result = service.saveRecommendation(productRec);

            // save вызывается, setProductRecommendation не вызывается (пустой forEach)
            verify(productRecommendationRepository).save(productRec);
            // forEach по пустому HashSet не вызывает никаких методов Rule

            assertThat(result).isEqualTo(productRec);
        }

        @Test
        @DisplayName("Одно правило — один вызов setProductRecommendation")
        void singleRule() {
            ProductRecommendation productRec = new ProductRecommendation();
            Rule rule = mock(Rule.class);
            productRec.setRecommendationRules(new HashSet<>(List.of(rule)));

            when(productRecommendationRepository.save(any())).thenReturn(productRec);

            service.saveRecommendation(productRec);

            verify(rule).setProductRecommendation(productRec);
            verify(productRecommendationRepository).save(productRec);
        }
    }

    // ==================== getAll ====================

    @Nested
    @DisplayName("getAll")
    class GetAll {

        @Test
        @DisplayName("Делегирование в productRecommendationRepository.findAll()")
        void delegatesToRepository() {
            List<ProductRecommendation> expected = List.of(
                    new ProductRecommendation(),
                    new ProductRecommendation()
            );
            when(productRecommendationRepository.findAll()).thenReturn(expected);

            Collection<ProductRecommendation> result = service.getAll();

            assertThat(result).hasSize(2);
            verify(productRecommendationRepository).findAll();
        }

        @Test
        @DisplayName("Пустой результат")
        void emptyResult() {
            when(productRecommendationRepository.findAll()).thenReturn(Collections.emptyList());

            Collection<ProductRecommendation> result = service.getAll();

            assertThat(result).isEmpty();
        }
    }

    // ==================== deleteById ====================

    @Nested
    @DisplayName("deleteById")
    class DeleteById {

        @Test
        @DisplayName("Делегирование в productRecommendationRepository.deleteById(id)")
        void delegatesToRepository() {
            long id = 42L;

            service.deleteById(id);

            verify(productRecommendationRepository).deleteById(id);
        }

        @Test
        @DisplayName("deleteById с нулевым id")
        void deleteByIdZero() {
            service.deleteById(0L);

            verify(productRecommendationRepository).deleteById(0L);
        }
    }
}
