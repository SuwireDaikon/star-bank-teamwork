package com.credit.recommendations.main.model.dto.repository;

public record UserTransactionInformationDto(UserProductTypeTransactionTypeDto userProductTypeTransactionTypeDto,
                                            Integer amount, Integer count) {
}
