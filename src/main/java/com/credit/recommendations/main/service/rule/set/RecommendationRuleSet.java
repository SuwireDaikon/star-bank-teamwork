package com.credit.recommendations.main.service.rule.set;

import com.credit.recommendations.main.model.dto.controller.ProductDto;
import com.credit.recommendations.main.model.UserInformation;

import java.util.Optional;

public interface RecommendationRuleSet {
    Optional<ProductDto> checkRecommendationByUserInformation(UserInformation userInformation);
}
