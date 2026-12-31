package com.credit.recommendations.main.model.dto.controller;

import com.credit.recommendations.main.model.ProductRecommendation;

import java.util.Collection;

/**
 * Обёртка для правил, чтобы вид был {"data": [...] }
 */
public record RulesResponseDto (Collection<ProductRecommendation> data) {
}
