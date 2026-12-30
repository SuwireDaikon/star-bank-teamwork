package com.credit.recommendations.main.model;


import com.credit.recommendations.main.model.dto.controller.ProductDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
public class ProductRecommendation {
    @Id
    @GeneratedValue
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private long id;

    @Column(name = "product_name")
    @JsonProperty("product_name")
    private String productName;
    @Column(name = "product_id")
    @JsonProperty("product_id")
    private UUID productId;
    @Column(name = "product_text")
    @JsonProperty("product_text")
    private String productText;

    //Правило удалится, если удалится продукт рекомендации. -> CascadeType.ALL
    //При удалении ссылки на продукт рекомендации у правила, правило удалится -> orphanRemoval = true
    //Связь между рекомендацией продукта и правилами внутри поля productRecommendation -> mappedBy = "productRecommendation"
    @JsonProperty("rule")
    @OneToMany(mappedBy = "productRecommendation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Rule> recommendationRules = new HashSet<>();


    public Set<Rule> getRecommendationRules() {
        return recommendationRules;
    }


    public ProductDto toDto() {
        return new ProductDto(productName, productId, productText);
    }

    public ProductRecommendation() {
    }

    public void setRecommendationRules(Set<Rule> recommendationRules) {
        this.recommendationRules = recommendationRules;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setProductText(String productText) {
        this.productText = productText;
    }

    public String getProductText() {
        return productText;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public UUID getProductId() {
        return productId;
    }

    //Продукты рекомендации равны, если равны их имена, id, описание, списки правил
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ProductRecommendation that = (ProductRecommendation) o;
        return Objects.equals(productName, that.productName) && Objects.equals(productId, that.productId) && Objects.equals(productText, that.productText) && Objects.equals(recommendationRules, that.recommendationRules);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productName, productId, productText, recommendationRules);
    }
}
