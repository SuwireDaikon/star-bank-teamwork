package com.credit.recommendations.main.service.rule.set;

import com.credit.recommendations.main.model.TransactionsInformation;
import com.credit.recommendations.main.model.dto.controller.ProductDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.credit.recommendations.main.model.enums.ProductType.*;
import static com.credit.recommendations.main.model.enums.TransactionType.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvestFiveHundredRuleTest {

    private InvestFiveHundredRule rule;

    @Mock
    private TransactionsInformation transactionsInformation;

    @BeforeEach
    void setUp() {
        rule = new InvestFiveHundredRule();
    }

    // ==================== ПОЗИТИВНЫЕ СЦЕНАРИИ ====================

    @Nested
    @DisplayName("Позитивные сценарии — рекомендация возвращается")
    class PositiveScenarios {

        @Test
        @DisplayName("DEBIT есть, INVEST нет, SAVING deposit > 1000")
        void allConditionsMet() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(transactionsInformation.isUsedProductType(INVEST)).thenReturn(false);
            when(transactionsInformation.getSum(SAVING, DEPOSIT)).thenReturn(1_001);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isPresent();
            ProductDto dto = result.get();
            assertThat(dto.name()).isEqualTo("Invest 500");
            assertThat(dto.id().toString()).isEqualTo("147f6a0f-3b91-413b-ab99-87f081d60d5a");
            assertThat(dto.description()).isNotEmpty();
        }

        @Test
        @DisplayName("DEBIT есть, INVEST нет, SAVING deposit большой")
        void largeSavingDeposit() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(transactionsInformation.isUsedProductType(INVEST)).thenReturn(false);
            when(transactionsInformation.getSum(SAVING, DEPOSIT)).thenReturn(100_000);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isPresent();
            assertThat(result.get().name()).isEqualTo("Invest 500");
        }
    }

    // ==================== НЕГАТИВНЫЕ СЦЕНАРИИ ====================

    @Nested
    @DisplayName("Негативные сценарии — рекомендация НЕ возвращается")
    class NegativeScenarios {

        @Test
        @DisplayName("Нет DEBIT продукта")
        void noDebitProduct() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(false);
            // isUsedProductType(INVEST) и getSum НЕ заглушаем — short-circuit AND

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT есть, но есть INVEST")
        void hasInvestProduct() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(transactionsInformation.isUsedProductType(INVEST)).thenReturn(true);
            // getSum НЕ заглушаем — short-circuit: !true = false

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT есть, INVEST нет, но SAVING deposit = 0")
        void savingDepositZero() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(transactionsInformation.isUsedProductType(INVEST)).thenReturn(false);
            when(transactionsInformation.getSum(SAVING, DEPOSIT)).thenReturn(0);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT есть, INVEST нет, SAVING deposit < 1000")
        void savingDepositBelow1000() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(transactionsInformation.isUsedProductType(INVEST)).thenReturn(false);
            when(transactionsInformation.getSum(SAVING, DEPOSIT)).thenReturn(999);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Нет DEBIT и есть INVEST (оба условия нарушены)")
        void noDebitAndHasInvest() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(false);
            // isUsedProductType(INVEST) НЕ заглушаем — short-circuit: DEBIT=false

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Нет DEBIT, INVEST нет, но SAVING deposit > 1000")
        void noDebit_butSavingAbove1000() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(false);
            // isUsedProductType(INVEST) и getSum НЕ заглушаем — short-circuit: DEBIT=false

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }
    }

    // ==================== ГРАНИЧНЫЕ УСЛОВИЯ ====================

    @Nested
    @DisplayName("Граничные условия")
    class BoundaryConditions {

        @Test
        @DisplayName("Граница порога: SAVING deposit == 1001 (строго больше 1000)")
        void boundary_savingDeposit1001() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(transactionsInformation.isUsedProductType(INVEST)).thenReturn(false);
            when(transactionsInformation.getSum(SAVING, DEPOSIT)).thenReturn(1_001);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isPresent();
        }

        @Test
        @DisplayName("Граница порога: SAVING deposit == 1000 (не строго больше)")
        void boundary_savingDepositExactly1000() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(transactionsInformation.isUsedProductType(INVEST)).thenReturn(false);
            when(transactionsInformation.getSum(SAVING, DEPOSIT)).thenReturn(1_000);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Граница порога: SAVING deposit == 999 (не добирает)")
        void boundary_savingDeposit999() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(transactionsInformation.isUsedProductType(INVEST)).thenReturn(false);
            when(transactionsInformation.getSum(SAVING, DEPOSIT)).thenReturn(999);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Все условия выполнены, SAVING deposit = 1002")
        void boundary_savingDeposit1002() {
            when(transactionsInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(transactionsInformation.isUsedProductType(INVEST)).thenReturn(false);
            when(transactionsInformation.getSum(SAVING, DEPOSIT)).thenReturn(1_002);

            Optional<ProductDto> result = rule.checkRecommendationByTransactionsInformation(transactionsInformation);

            assertThat(result).isPresent();
        }
    }
}
