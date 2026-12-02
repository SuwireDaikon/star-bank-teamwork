package com.credit.recommendations.main.service.rule.set;

import com.credit.recommendations.main.model.dto.ProductDto;
import com.credit.recommendations.main.model.UserInformation;
import com.credit.recommendations.main.model.enums.ProductType;

import java.util.Optional;

public interface RecommendationRuleSet {
    String DEBIT = ProductType.DEBIT.name();
    String INVEST = ProductType.INVEST.name();
    String CREDIT = ProductType.CREDIT.name();
    String SAVING = ProductType.SAVING.name();

    Optional<ProductDto> checkRecommendationByUserInformation(UserInformation userInformation);
}
