package com.credit.recommendations.main.model.dto.controller;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

/**
 * Как должен выглядеть внутри списка <br>
 * [{"name": <имя продукта>, "id": <id продукта>, "text": "текстовое описание продукта"}, ...]
 */

public record ProductDto(String name, UUID id, String description) {

    @Override
    @JsonProperty("text")
    public String description() {
        return description;
    }

}
