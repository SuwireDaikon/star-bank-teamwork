package com.credit.recommendations.main.model.dto.repository;

import java.util.Objects;

public record UserProductTypeTransactionTypeDto(String productType, String TransactionType) {

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserProductTypeTransactionTypeDto that = (UserProductTypeTransactionTypeDto) o;
        return Objects.equals(productType, that.productType) && Objects.equals(TransactionType, that.TransactionType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productType, TransactionType);
    }
}
