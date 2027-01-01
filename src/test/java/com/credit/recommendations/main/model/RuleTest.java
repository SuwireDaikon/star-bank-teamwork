package com.credit.recommendations.main.model;

import com.credit.recommendations.main.model.enums.QueryTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.credit.recommendations.main.model.enums.ProductType.*;
import static com.credit.recommendations.main.model.enums.TransactionType.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RuleTest {

    private Rule rule;

    @Mock
    private TransactionsInformation transactionsInformation;

    @BeforeEach
    void setUp() {
        rule = new Rule();
    }

    // ==================== TRANSACTION_SUM_COMPARE ====================

    @Nested
    @DisplayName("TRANSACTION_SUM_COMPARE — сравнение суммы с константой")
    class TransactionSumCompare {

        @Test
        @DisplayName("operator '>' — сумма строго больше константы")
        void greaterOperator() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", ">", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(1_001);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '>' — сумма равна константе (не проходит)")
        void greaterOperator_equal() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", ">", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(1_000);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("operator '<' — сумма строго меньше константы")
        void lessOperator() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "<", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(999);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '<' — сумма равна константе (не проходит)")
        void lessOperator_equal() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "<", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(1_000);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("operator '=' — сумма равна константе")
        void equalsOperator() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "=", "5000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(5_000);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '=' — сумма не равна константе")
        void equalsOperator_notEqual() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "=", "5000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(5_001);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("operator '>=' — сумма больше или равна константе")
        void greaterEqualOperator() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", ">=", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(1_000);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '>=' — сумма больше константы")
        void greaterEqualOperator_above() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", ">=", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(1_001);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '>=' — сумма меньше константы (не проходит)")
        void greaterEqualOperator_below() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", ">=", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(999);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("operator '<=' — сумма меньше или равна константе")
        void lessEqualOperator() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "<=", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(1_000);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '<=' — сумма меньше константы")
        void lessEqualOperator_below() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "<=", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(999);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '<=' — сумма больше константы (не проходит)")
        void lessEqualOperator_above() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "<=", "1000"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(1_001);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("Граничное: сумма = 0, константа = 0, operator '='")
        void zeroValues() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "=", "0"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(0);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("Граничное: сумма = 0, константа = 1, operator '<'")
        void zeroBelowOne() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "<", "1"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(0);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("Граничное: сумма = Integer.MAX_VALUE, константа = MAX_VALUE, operator '='")
        void maxValue() {
            int maxVal = Integer.MAX_VALUE;
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", "=", String.valueOf(maxVal)));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(maxVal);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }
    }

    // ==================== TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW ====================

    @Nested
    @DisplayName("TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW — сравнение deposit vs withdraw")
    class DepositWithdrawCompare {

        @Test
        @DisplayName("operator '>' — deposit > withdraw")
        void greaterOperator_depositWins() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", ">"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(50_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(40_000);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '>' — deposit < withdraw (не проходит)")
        void greaterOperator_withdrawWins() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", ">"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(40_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(50_000);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("operator '>' — deposit == withdraw (не проходит)")
        void greaterOperator_equal() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", ">"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(50_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(50_000);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("operator '<' — deposit < withdraw")
        void lessOperator_withdrawWins() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", "<"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(30_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(40_000);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '<' — deposit > withdraw (не проходит)")
        void lessOperator_depositWins() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", "<"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(40_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(30_000);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("operator '>=' — deposit >= withdraw, равны")
        void greaterEqualOperator_equal() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", ">="));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(50_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(50_000);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '>=' — deposit >= withdraw, deposit больше")
        void greaterEqualOperator_depositMore() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", ">="));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(60_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(50_000);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '<=' — deposit <= withdraw, равны")
        void lessEqualOperator_equal() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", "<="));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(50_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(50_000);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("operator '<=' — deposit <= withdraw, deposit меньше")
        void lessEqualOperator_depositLess() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", "<="));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(40_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(50_000);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("Граничное: deposit = 0, withdraw = 0, operator '<='")
        void zeroValues() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", "<="));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(0);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(0);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("Граничное: deposit = 1, withdraw = 0, operator '>'")
        void depositOneWithdrawZero() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", ">"));
            rule.setNegate(false);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(1);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(0);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }
    }

    // ==================== USER_OF ====================

    @Nested
    @DisplayName("USER_OF — проверка использования продукта")
    class UserOf {

        @Test
        @DisplayName("Пользователь использует продукт — true")
        void userUsesProduct() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("DEBIT"));
            rule.setNegate(false);

            when(transactionsInformation.isUsedProductType("DEBIT")).thenReturn(true);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("Пользователь не использует продукт — false")
        void userDoesNotUseProduct() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("INVEST"));
            rule.setNegate(false);

            when(transactionsInformation.isUsedProductType("INVEST")).thenReturn(false);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("С типом SAVING")
        void savingProduct() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("SAVING"));
            rule.setNegate(false);

            when(transactionsInformation.isUsedProductType("SAVING")).thenReturn(true);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("С типом CREDIT")
        void creditProduct() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("CREDIT"));
            rule.setNegate(false);

            when(transactionsInformation.isUsedProductType("CREDIT")).thenReturn(false);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }
    }

    // ==================== ACTIVE_USER_OF ====================

    @Nested
    @DisplayName("ACTIVE_USER_OF — проверка активного пользователя (>= 5 транзакций)")
    class ActiveUserOf {

        @Test
        @DisplayName("5 транзакций — активный пользователь")
        void exactlyFiveTransactions() {
            rule.setQuery(QueryTypes.ACTIVE_USER_OF);
            rule.setArguments(List.of("DEBIT"));
            rule.setNegate(false);

            when(transactionsInformation.getTotalTransactionsCountByProductType("DEBIT")).thenReturn(5);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("6 транзакций — активный пользователь")
        void sixTransactions() {
            rule.setQuery(QueryTypes.ACTIVE_USER_OF);
            rule.setArguments(List.of("DEBIT"));
            rule.setNegate(false);

            when(transactionsInformation.getTotalTransactionsCountByProductType("DEBIT")).thenReturn(6);

            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("4 транзакции — не активный пользователь")
        void fourTransactions() {
            rule.setQuery(QueryTypes.ACTIVE_USER_OF);
            rule.setArguments(List.of("DEBIT"));
            rule.setNegate(false);

            when(transactionsInformation.getTotalTransactionsCountByProductType("DEBIT")).thenReturn(4);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("0 транзакций — не активный пользователь")
        void zeroTransactions() {
            rule.setQuery(QueryTypes.ACTIVE_USER_OF);
            rule.setArguments(List.of("DEBIT"));
            rule.setNegate(false);

            when(transactionsInformation.getTotalTransactionsCountByProductType("DEBIT")).thenReturn(0);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("1 транзакция — не активный пользователь")
        void oneTransaction() {
            rule.setQuery(QueryTypes.ACTIVE_USER_OF);
            rule.setArguments(List.of("SAVING"));
            rule.setNegate(false);

            when(transactionsInformation.getTotalTransactionsCountByProductType("SAVING")).thenReturn(1);

            assertThat(rule.check(transactionsInformation)).isFalse();
        }
    }

    // ==================== NEGATE (XOR инверсия) ====================

    @Nested
    @DisplayName("Negate — инверсия результата через XOR")
    class Negate {

        @Test
        @DisplayName("negate = false — результат не инвертируется")
        void negateFalse_noChange() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("DEBIT"));
            rule.setNegate(false);

            when(transactionsInformation.isUsedProductType("DEBIT")).thenReturn(true);

            // true ^ false = true
            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("negate = true — результат инвертируется")
        void negateTrue_inverted() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("DEBIT"));
            rule.setNegate(true);

            when(transactionsInformation.isUsedProductType("DEBIT")).thenReturn(true);

            // true ^ true = false
            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("negate = true, исходный false — инвертируется в true")
        void negateTrue_originalFalse() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("INVEST"));
            rule.setNegate(true);

            when(transactionsInformation.isUsedProductType("INVEST")).thenReturn(false);

            // false ^ true = true
            assertThat(rule.check(transactionsInformation)).isTrue();
        }

        @Test
        @DisplayName("negate = false, исходный false — остаётся false")
        void negateFalse_originalFalse() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("INVEST"));
            rule.setNegate(false);

            when(transactionsInformation.isUsedProductType("INVEST")).thenReturn(false);

            // false ^ false = false
            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("negate = true, TRANSACTION_SUM_COMPARE — инверсия >")
        void negateTrueWithGreaterThan() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of("DEBIT", "DEPOSIT", ">", "1000"));
            rule.setNegate(true);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(1_001);

            // true ^ true = false (сумма > 1000, но negate инвертирует)
            assertThat(rule.check(transactionsInformation)).isFalse();
        }

        @Test
        @DisplayName("negate = true, TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW — инверсия >")
        void negateTrueWithDepositWithdraw() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of("DEBIT", ">"));
            rule.setNegate(true);

            when(transactionsInformation.getSum(DEBIT.name(), DEPOSIT.name())).thenReturn(50_000);
            when(transactionsInformation.getSum(DEBIT.name(), WITHDRAW.name())).thenReturn(40_000);

            // true ^ true = false (deposit > withdraw, но negate инвертирует)
            assertThat(rule.check(transactionsInformation)).isFalse();
        }
    }

    // ==================== ГРАНИЧНЫЕ УСЛОВИЯ И ОШИБКИ ====================

    @Nested
    @DisplayName("Граничные условия и ошибки")
    class EdgeCases {

        @Test
        @DisplayName("negate = null — NullPointerException при auto-unboxing")
        void negateNull_throwsNPE() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("DEBIT"));
            rule.setNegate(null);

            when(transactionsInformation.isUsedProductType("DEBIT")).thenReturn(true);

            // result ^ null → auto-unboxing null → NPE
            assertThatThrownBy(() -> rule.check(transactionsInformation))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("negate = null, результат false — тоже NPE")
        void negateNull_resultFalse_throwsNPE() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(List.of("INVEST"));
            rule.setNegate(null);

            when(transactionsInformation.isUsedProductType("INVEST")).thenReturn(false);

            // false ^ null → auto-unboxing null → NPE
            assertThatThrownBy(() -> rule.check(transactionsInformation))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("query = null — NullPointerException при access field")
        void queryNull_throwsNPE() {
            rule.setQuery(null);
            rule.setArguments(List.of("DEBIT"));
            rule.setNegate(false);

            assertThatThrownBy(() -> rule.check(transactionsInformation))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("arguments = null — NullPointerException при access field")
        void argumentsNull_throwsNPE() {
            rule.setQuery(QueryTypes.USER_OF);
            rule.setArguments(null);
            rule.setNegate(false);

            assertThatThrownBy(() -> rule.check(transactionsInformation))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("TRANSACTION_SUM_COMPARE с пустыми arguments — IndexOutOfBoundsException")
        void emptyArguments_throwsIndexOutOfBounds() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE);
            rule.setArguments(List.of());
            rule.setNegate(false);

            assertThatThrownBy(() -> rule.check(transactionsInformation))
                    .isInstanceOf(IndexOutOfBoundsException.class);
        }

        @Test
        @DisplayName("TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW с пустыми arguments — IndexOutOfBoundsException")
        void emptyArgumentsDepositWithdraw_throwsIndexOutOfBounds() {
            rule.setQuery(QueryTypes.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW);
            rule.setArguments(List.of());
            rule.setNegate(false);

            assertThatThrownBy(() -> rule.check(transactionsInformation))
                    .isInstanceOf(IndexOutOfBoundsException.class);
        }

        @Test
        @DisplayName("Неизвестный QueryTypes — NullPointerException при access field")
        void unknownQueryType_throwsNPE() {
            rule.setQuery(null); // functionMap не содержит null
            rule.setArguments(List.of());
            rule.setNegate(false);

            // functionMap.get(null) = null → null.apply(...) → NPE
            assertThatThrownBy(() -> rule.check(transactionsInformation))
                    .isInstanceOf(NullPointerException.class);
        }
    }
}
