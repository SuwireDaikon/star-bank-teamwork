package com.credit.recommendations.main.model.dto.controller;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

/**
 * Как должен выглядеть JSON<br>
 * {<br>
 * "user_id": <user_id>,<br>
 * "recommendations": [
 * {"name": <имя продукта>, "id": <id продукта>, "text": "текстовое описание продукта"},
 * ...
 * ]<br>
 * }
 */

public record UserRecommendationsDto(UUID userId, List<ProductDto> recommendations) {


    @Override
    @JsonProperty("user_id")
    public UUID userId() {
        return userId;
    }
}


