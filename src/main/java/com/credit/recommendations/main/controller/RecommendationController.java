package com.credit.recommendations.main.controller;

import com.credit.recommendations.main.model.ProductRecommendationRule;
import com.credit.recommendations.main.model.dto.controller.UserRecommendationsDto;
import com.credit.recommendations.main.service.RecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.UUID;

@RestController
public class RecommendationController {

    private final RecommendationService recommendationService;
//    private static final Logger logger = LoggerFactory.getLogger(RecommendationController.class);

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/recommendation/{userId}")
    public ResponseEntity<UserRecommendationsDto> getUserRecommendations(@PathVariable UUID userId) {

        return ResponseEntity.ok(recommendationService.getUserRecommendationsDTO(userId));
    }

    @PostMapping("/rule")
    public ProductRecommendationRule postProductRecommendationRule(@RequestBody ProductRecommendationRule productRecommendationRule) {
        return recommendationService.saveRecommendation(productRecommendationRule);
    }

    @GetMapping("/rule")
    public ResponseEntity<Collection<ProductRecommendationRule>> getProductRecommendationRule(){
        return ResponseEntity.ok(recommendationService.getAll());
    }

    @DeleteMapping("/rule/{id}")
    public ResponseEntity<Void> deleteProductRecommendationRuleById(@PathVariable long id){
        recommendationService.deteleById(id);
        return ResponseEntity.noContent().build();
    }
}
