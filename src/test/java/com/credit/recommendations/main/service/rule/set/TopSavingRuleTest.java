package com.credit.recommendations.main.service.rule.set;

import com.credit.recommendations.main.model.UserInformation;
import com.credit.recommendations.main.model.dto.controller.ProductDto;
import com.credit.recommendations.main.model.enums.ProductType;
import com.credit.recommendations.main.model.enums.TransactionType;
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
class TopSavingRuleTest {

    private TopSavingRule rule;

    @Mock
    private UserInformation userInformation;

    @BeforeEach
    void setUp() {
        rule = new TopSavingRule();
    }

    // ==================== ПОЗИТИВНЫЕ СЦЕНАРИИ ====================

    @Nested
    @DisplayName("Позитивные сценарии — рекомендация возвращается")
    class PositiveScenarios {

        @Test
        @DisplayName("DEBIT депозит >= 50000, DEBIT deposit > withdraw")
        void debitDepositExactly50000_depositGreaterThanWithdraw() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(50_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(40_000);
            // SAVING НЕ заглушаем — short-circuit OR: DEBIT >= 50000, SAVING не вызывается

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isPresent();
            ProductDto dto = result.get();
            assertThat(dto.name()).isEqualTo("Top Saving");
            assertThat(dto.id().toString()).isEqualTo("59efc529-2fff-41af-baff-90ccd7402925");
            assertThat(dto.description()).isNotEmpty();
        }

        @Test
        @DisplayName("DEBIT депозит > 50000, DEBIT deposit > withdraw")
        void debitDepositAbove50000_depositGreaterThanWithdraw() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(50_001);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(10_000);
            // SAVING НЕ заглушаем — short-circuit OR

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isPresent();
            assertThat(result.get().name()).isEqualTo("Top Saving");
        }

        @Test
        @DisplayName("SAVING депозит >= 50000, DEBIT < 50000 (OR срабатывает через SAVING)")
        void savingDepositExactly50000_satisfiesOrCondition() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(1_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(500);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(50_000);

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isPresent();
            assertThat(result.get().name()).isEqualTo("Top Saving");
        }

        @Test
        @DisplayName("SAVING депозит > 50000, DEBIT deposit < 50000 (OR срабатывает)")
        void savingDepositAbove50000_debitBelow50000() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(1_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(500);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(50_001);

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isPresent();
            assertThat(result.get().name()).isEqualTo("Top Saving");
        }

        @Test
        @DisplayName("DEBIT deposit > withdraw, сумма больше порога, DEBIT используется")
        void allConditionsMet_largeNumbers() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(1_000_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(500_000);
            // SAVING НЕ заглушаем — short-circuit OR

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isPresent();
        }

        @Test
        @DisplayName("DEBIT deposit > withdraw с разницей в 1 (граничная разница)")
        void depositExceedsWithdrawByOne() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(100);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(99);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(50_000);

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isPresent();
        }
    }

    // ==================== НЕГАТИВНЫЕ СЦЕНАРИИ ====================

    @Nested
    @DisplayName("Негативные сценарии — рекомендация НЕ возвращается")
    class NegativeScenarios {

        @Test
        @DisplayName("Нет DEBIT продукта")
        void noDebitProduct() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(false);
            // getSum НЕ заглушаем — short-circuit: isUsedProductType(DEBIT)=false, дальше не идёт

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT deposit < 50000 и SAVING deposit < 50000")
        void bothDepositsBelow50000() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(49_999);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(49_999);
            // getSum(DEBIT, WITHDRAW) НЕ заглушаем — short-circuit OR: DEBIT=49999 < 50000, SAVING=49999 < 50000 → OR=false

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT deposit ровно 49999 (не добирает до порога)")
        void debitDepositJustBelowThreshold() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(49_999);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(0);
            // getSum(DEBIT, WITHDRAW) НЕ заглушаем — short-circuit OR: DEBIT=49999 < 50000, SAVING=0 < 50000 → OR=false

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT deposit == DEBIT withdraw (не строго больше)")
        void depositEqualsWithdraw() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(60_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(60_000);
            // SAVING НЕ заглушаем — short-circuit OR: DEBIT >= 50000

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT deposit < DEBIT withdraw")
        void depositLessThanWithdraw() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(30_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(40_000);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(60_000);

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Все условия выполнены кроме третьего (deposit < withdraw)")
        void depositLessThanWithdraw_bothThresholdsMet() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(60_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(60_001);
            // SAVING НЕ заглушаем — short-circuit OR: DEBIT >= 50000

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("DEBIT deposit >= 50000, deposit <= withdraw")
        void onlyDebitMeetsThreshold_butWithdrawConditionFails() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(50_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(50_000);
            // SAVING НЕ заглушаем — short-circuit OR

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Только CREDIT продукт (нет DEBIT)")
        void onlyCreditProduct() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(false);
            // isUsedProductType(CREDIT) и getSum НЕ заглушаем — short-circuit AND: DEBIT=false → правило сразу возвращает empty

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }
    }

    // ==================== ГРАНИЧНЫЕ УСЛОВИЯ ====================

    @Nested
    @DisplayName("Граничные условия")
    class BoundaryConditions {

        @Test
        @DisplayName("Граница порога: DEBIT deposit == 50000 (>= срабатывает)")
        void boundary_depositEqualsExactly50000() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(50_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(0);
            // SAVING НЕ заглушаем — short-circuit OR

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isPresent();
        }

        @Test
        @DisplayName("Граница порога: DEPOSIT == 0, WITHDRAW == 0 (0 >= 50000 false, 0 > 0 false)")
        void boundary_allZeros() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(0);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(0);
            // getSum(DEBIT, WITHDRAW) НЕ заглушаем — short-circuit OR: DEBIT=0 < 50000, SAVING=0 < 50000 → OR=false, && не доходит до условия >

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Граница: DEBIT deposit == 1, WITHDRAW == 0 (разница 1, но сумма < 50000)")
        void boundary_depositOne_withdrawZero_belowThreshold() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(1);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(0);
            // getSum(DEBIT, WITHDRAW) НЕ заглушаем — short-circuit OR: DEBIT=1 < 50000, SAVING=0 < 50000 → OR=false

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Граница: DEBIT deposit == 50000, WITHDRAW == 49999 (разница 1, сумма на пороге)")
        void boundary_deposit50000_withdraw49999() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(50_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(49_999);
            // SAVING НЕ заглушаем — short-circuit OR

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isPresent();
        }

        @Test
        @DisplayName("SAVING deposit == 49999 (не добирает до порога OR)")
        void boundary_savingDeposit49999() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(100);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(49_999);
            // getSum(DEBIT, WITHDRAW) НЕ заглушаем — short-circuit OR: DEBIT=100 < 50000, SAVING=49999 < 50000 → OR=false

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("SAVING deposit == 50000, DEBIT deposit == 1, WITHDRAW == 0")
        void boundary_savingDepositExactly50000_debitSmall() {
            when(userInformation.isUsedProductType(DEBIT)).thenReturn(true);
            when(userInformation.getSum(DEBIT, DEPOSIT)).thenReturn(1);
            when(userInformation.getSum(SAVING, DEPOSIT)).thenReturn(50_000);
            when(userInformation.getSum(DEBIT, WITHDRAW)).thenReturn(0);

            Optional<ProductDto> result = rule.checkRecommendationByUserInformation(userInformation);

            assertThat(result).isPresent();
        }
    }
}
