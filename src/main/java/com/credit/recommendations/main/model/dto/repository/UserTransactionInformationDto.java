package com.credit.recommendations.main.model.dto.repository;

import java.util.Objects;

public record UserTransactionInformationDto(UserProductTypeTransactionTypeDto userProductTypeTransactionTypeDto,
                                            Integer amount, Integer count) {


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserTransactionInformationDto that = (UserTransactionInformationDto) o;
        return Objects.equals(count, that.count) && Objects.equals(amount, that.amount) && Objects.equals(userProductTypeTransactionTypeDto, that.userProductTypeTransactionTypeDto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userProductTypeTransactionTypeDto, amount, count);
    }
}
