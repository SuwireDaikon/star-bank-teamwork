package com.credit.recommendations.main.service.rule.set;

import com.credit.recommendations.main.model.TransactionsInformation;
import com.credit.recommendations.main.model.dto.controller.ProductDto;

import java.util.Optional;

public interface RecommendationRuleSet {
    Optional<ProductDto> checkRecommendationByTransactionsInformation(TransactionsInformation transactionsInformation);
}
