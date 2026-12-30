package com.credit.recommendations.main.model.enums;

public enum QueryTypes {
    /** 1 аргумент - тип продукта */
    USER_OF(1),
    /** 1 аргумент - тип продукта */
    ACTIVE_USER_OF(1),
    /** 4 аргумента - тип продукта, тип транзакции, оператор сравнения, константа: сумма по (тип продукта-тип транзакции) сравнивается с константой */
    TRANSACTION_SUM_COMPARE(4),
    /** 2 аргумента - тип продукта, оператор сравнения: последовательность -> deposit -> оператор сравнения -> withdraw, где deposit и withdraw - типы транзакций по типу продукта*/
    TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW(2);


    private final int argumentsListSize;

    QueryTypes(int argumentsListSize) {
        this.argumentsListSize = argumentsListSize;
    }

    public int getArgumentsListSize() {
        return argumentsListSize;
    }
}
