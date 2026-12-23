package com.credit.recommendations.main.service;

import com.credit.recommendations.main.model.UserInformation;
import com.credit.recommendations.main.model.dto.controller.UserRecommendationsDto;
import com.credit.recommendations.main.repository.RecommendationsRepository;
import com.credit.recommendations.main.service.rule.set.RecommendationRuleSet;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RecommendationService {

    private final List<RecommendationRuleSet> recommendationRuleSet;
    private final RecommendationsRepository recommendationsRepository;

    public RecommendationService(List<RecommendationRuleSet> recommendationRuleSet, RecommendationsRepository recommendationsRepository) {
        this.recommendationRuleSet = recommendationRuleSet;
        this.recommendationsRepository = recommendationsRepository;
    }

    public UserRecommendationsDto getUserRecommendationsDTO (UUID userId){
        UserInformation userInformation = new UserInformation(userId, recommendationsRepository);
        return new UserRecommendationsDto(userId
                , recommendationRuleSet.stream()
                .map(r -> r.checkRecommendationByUserInformation(userInformation))
                .flatMap(Optional::stream)
                .toList());
    }
}
