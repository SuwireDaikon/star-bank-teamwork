package com.credit.recommendations.main.service.rule.set;

import com.credit.recommendations.main.model.TransactionsInformation;
import com.credit.recommendations.main.model.dto.controller.ProductDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.credit.recommendations.main.model.enums.ProductType.*;
import static com.credit.recommendations.main.model.enums.TransactionType.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SimpleCreditRuleTest {

    private SimpleCreditRule rule;

    @Mock
    private TransactionsInformation transactionsInformation;

    @BeforeEach
    void setUp() {
        rule = new SimpleCreditRule();
    }

    // ==================== ПОЗИТИВНЫЕ СЦЕНАРИИ ====================

    @Nested
    @DisplayName("Позитивные сценарии — рекомендация возвращается")
    class PositiveScenarios {

        @Test
        @DisplayName("Все условия выполнены: нет CREDIT, deposit > withdraw, withdraw > 100000")
        void allConditionsMet() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(false);
            when(transactionsInformation.getSum(DEBIT, DEPOSIT)).thenReturn(200_000);
            when(transactionsInformation.getSum(DEBIT, WITHDRAW)).thenReturn(150_000);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isPresent();
            ProductDto dto = result.get();
            assertThat(dto.name()).isEqualTo("Простой кредит");
            assertThat(dto.id().toString()).isEqualTo("ab138afb-f3ba-4a93-b74f-0fcee86d447f");
            assertThat(dto.description()).isNotEmpty();
        }

        @Test
        @DisplayName("Граничный позитивный: withdraw = 100001, deposit = 100002")
        void boundaryPositive() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(false);
            when(transactionsInformation.getSum(DEBIT, DEPOSIT)).thenReturn(100_002);
            when(transactionsInformation.getSum(DEBIT, WITHDRAW)).thenReturn(100_001);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isPresent();
            assertThat(result.get().name()).isEqualTo("Простой кредит");
        }

        @Test
        @DisplayName("Большие суммы: deposit и withdraw значительно больше 100000")
        void largeNumbers() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(false);
            when(transactionsInformation.getSum(DEBIT, DEPOSIT)).thenReturn(5_000_000);
            when(transactionsInformation.getSum(DEBIT, WITHDRAW)).thenReturn(4_000_000);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isPresent();
        }
    }

    // ==================== НЕГАТИВНЫЕ СЦЕНАРИИ ====================

    @Nested
    @DisplayName("Негативные сценарии — рекомендация НЕ возвращается")
    class NegativeScenarios {

        @Test
        @DisplayName("Пользователь уже использует CREDIT")
        void userHasCreditProduct() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(true);
            // getSum НЕ заглушаем — short-circuit: !true = false

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT deposit == DEBIT withdraw (не строго больше)")
        void depositEqualsWithdraw() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(false);
            when(transactionsInformation.getSum(DEBIT, DEPOSIT)).thenReturn(150_000);
            when(transactionsInformation.getSum(DEBIT, WITHDRAW)).thenReturn(150_000);
            // getSum(DEBIT, WITHDRAW) > 100000 НЕ заглушаем — short-circuit: 150000 > 150000 = false

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT deposit < DEBIT withdraw")
        void depositLessThanWithdraw() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(false);
            when(transactionsInformation.getSum(DEBIT, DEPOSIT)).thenReturn(100_000);
            when(transactionsInformation.getSum(DEBIT, WITHDRAW)).thenReturn(150_000);
            // getSum(DEBIT, WITHDRAW) > 100000 НЕ заглушаем — short-circuit

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT deposit > DEBIT withdraw, но withdraw <= 100000")
        void withdrawBelowThreshold() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(false);
            when(transactionsInformation.getSum(DEBIT, DEPOSIT)).thenReturn(150_000);
            when(transactionsInformation.getSum(DEBIT, WITHDRAW)).thenReturn(100_000);
            // getSum(DEBIT, WITHDRAW) > 100000 НЕ заглушаем — short-circuit: 100000 > 100000 = false

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT deposit > DEBIT withdraw, withdraw > 100000, но CREDIT есть")
        void creditExists_allOtherMet() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(true);
            // getSum НЕ заглушаем — short-circuit: !true = false

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }
    }

    // ==================== ГРАНИЧНЫЕ УСЛОВИЯ ====================

    @Nested
    @DisplayName("Граничные условия — ParameterizedTest")
    class BoundaryConditions {

        @ParameterizedTest(name = "withdraw={0}, deposit={1} → expected={2}")
        @CsvSource({
                "100000, 100001, false",    // withdraw = 100000, не > 100000
                "100001, 100001, false",    // deposit == withdraw, не >
                "100001, 100000, false",    // deposit < withdraw
                "100001, 100002, true",     // deposit > withdraw, withdraw > 100000
                "0, 0, false"               // все нули
        })
        @DisplayName("Граничные значения withdraw и deposit")
        void boundaryWithdrawAndDeposit(int withdraw, int deposit, boolean expected) {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(false);
            when(transactionsInformation.getSum(DEBIT, DEPOSIT)).thenReturn(deposit);
            when(transactionsInformation.getSum(DEBIT, WITHDRAW)).thenReturn(withdraw);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            if (expected) {
                assertThat(result).isPresent();
                assertThat(result.get().name()).isEqualTo("Простой кредит");
            } else {
                assertThat(result).isEmpty();
            }
        }

        @Test
        @DisplayName("withdraw = 100002, deposit = 100003 (запас 2)")
        void withdraw100002_deposit100003() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(false);
            when(transactionsInformation.getSum(DEBIT, DEPOSIT)).thenReturn(100_003);
            when(transactionsInformation.getSum(DEBIT, WITHDRAW)).thenReturn(100_002);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isPresent();
        }

        @Test
        @DisplayName("withdraw = 99999, deposit = 100000 (не добирает до порога)")
        void withdraw99999_deposit100000() {
            when(transactionsInformation.isUsedProductType(CREDIT)).thenReturn(false);
            when(transactionsInformation.getSum(DEBIT, DEPOSIT)).thenReturn(100_000);
            when(transactionsInformation.getSum(DEBIT, WITHDRAW)).thenReturn(99_999);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }
    }
}
