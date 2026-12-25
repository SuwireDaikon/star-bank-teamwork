package com.credit.recommendations.main.model;


import com.credit.recommendations.main.model.dto.controller.ProductDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
public class ProductRecommendationRule {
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

    @JsonProperty("rule")
    @OneToMany(mappedBy = "productRecommendationRule",cascade = CascadeType.ALL)//Каскад для добавления массива правил в БД
    private Set<Rule> recommendationRules = new HashSet<>();


    public Set<Rule> getRecommendationRules() {
        return recommendationRules;
    }


    public ProductDto toDto() {
        return new ProductDto(productName,productId,productText);
    }

    public ProductRecommendationRule(){}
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




    @Override
    public String toString() {
        return "ProductRecommendationRule{" +
                "id=" + id +
                ", productName='" + productName + '\'' +
                ", productId=" + productId +
                ", productText='" + productText + '\'' +
                ", recommendationRules=" + recommendationRules +
                '}';
    }
}
