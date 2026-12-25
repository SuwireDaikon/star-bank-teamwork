package com.credit.recommendations.main.service;

import com.credit.recommendations.main.model.ProductRecommendation;
import com.credit.recommendations.main.model.UserInformation;
import com.credit.recommendations.main.model.dto.controller.ProductDto;
import com.credit.recommendations.main.model.dto.controller.UserRecommendationsDto;
import com.credit.recommendations.main.repository.ProductRecommendationRulesRepository;
import com.credit.recommendations.main.repository.RecommendationsRepository;
import com.credit.recommendations.main.service.rule.set.RecommendationRuleSet;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final List<RecommendationRuleSet> recommendationRuleSet;
    private final RecommendationsRepository recommendationsRepository;
    private final ProductRecommendationRulesRepository productRecommendationRulesRepository;

    public RecommendationService(List<RecommendationRuleSet> recommendationRuleSet, RecommendationsRepository recommendationsRepository, ProductRecommendationRulesRepository productRecommendationRulesRepository) {
        this.recommendationRuleSet = recommendationRuleSet;
        this.recommendationsRepository = recommendationsRepository;
        this.productRecommendationRulesRepository = productRecommendationRulesRepository;
    }

    public UserRecommendationsDto getUserRecommendationsDTO(UUID userId) {

        //Создается объект с информацией о пользователе. Передаются параметры - репозиторий и id пользователя для получения информации о пользователе внутри этого объекта
        UserInformation userInformation = new UserInformation(userId, recommendationsRepository);

        Set<ProductDto> userRecommendationsSet = recommendationRuleSet.stream()
                .map(r -> r.checkRecommendationByUserInformation(userInformation))
                .flatMap(Optional::stream)
                .collect(Collectors.toSet());

        //поиск по правилам рекомендаций из базы данных PostgreSQL
        Set<ProductDto> userRecommendationsSetTwo = productRecommendationRulesRepository.findAll().stream()
                .filter(p -> p.getRecommendationRules().stream().allMatch(r -> r.check(userInformation)))
                .map(ProductRecommendation::toDto).collect(Collectors.toSet());

        userRecommendationsSetTwo.addAll(userRecommendationsSet);

        return new UserRecommendationsDto(userId, userRecommendationsSetTwo);
    }

    public ProductRecommendation saveRecommendation(ProductRecommendation productRecommendation) {
        productRecommendation.getRecommendationRules().forEach(r -> r.setProductRecommendation(productRecommendation));
        return productRecommendationRulesRepository.save(productRecommendation);
    }

    public Collection<ProductRecommendation> getAll() {
        return productRecommendationRulesRepository.findAll();
    }

    public void deleteById(long id) {
        productRecommendationRulesRepository.deleteById(id);
    }
}
