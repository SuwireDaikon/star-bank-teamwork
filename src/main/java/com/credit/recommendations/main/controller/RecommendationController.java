package com.credit.recommendations.main.controller;

import com.credit.recommendations.main.model.ProductRecommendation;
import com.credit.recommendations.main.model.dto.controller.RulesResponseDto;
import com.credit.recommendations.main.model.dto.controller.UserRecommendationsDto;
import com.credit.recommendations.main.model.dto.controller.Stats;
import com.credit.recommendations.main.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }


    @GetMapping("/recommendation/{userId}")
    public ResponseEntity<UserRecommendationsDto> getUserRecommendations(@PathVariable UUID userId) {
        return ResponseEntity.ok(
                new UserRecommendationsDto(userId, recommendationService.getUserRecommendationsDto(userId))
        );
    }

    @PostMapping("/rule")
    public ProductRecommendation saveProductRecommendationRule(@RequestBody ProductRecommendation productRecommendation) {
        return recommendationService.validateAndSaveRecommendation(productRecommendation);
    }

    @GetMapping("/rule")
    public ResponseEntity<RulesResponseDto> getProductRecommendationRule() {
        return ResponseEntity.ok(new RulesResponseDto(recommendationService.getAllProductRecommendationsCached()));
    }

    @GetMapping("/rule/stats")
    public ResponseEntity<Stats> getProductRecommendationsStats() {
        return ResponseEntity.ok(recommendationService.getProductRecommendationStats());
    }

    @DeleteMapping("/rule/{id}")
    public ResponseEntity<Void> deleteProductRecommendationRuleById(@PathVariable long id) {
        recommendationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
