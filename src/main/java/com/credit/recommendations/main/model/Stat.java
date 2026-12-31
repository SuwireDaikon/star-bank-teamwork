package com.credit.recommendations.main.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * Является классом OneToOne полностью зависимой от ProductRecommendation,
 * Цель: информация о ProductRecommendation не влияющая на логику выполнения самих рекомендаций
 * */
@Entity
public class Stat {

    @Id
    @JsonProperty("rule_id")
    @Column(name = "product_recommendation_id")
    private long id;

    @MapsId
    @JsonIgnore
    @OnDelete(action = OnDeleteAction.CASCADE)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_recommendation_id")
    private ProductRecommendation productRecommendation;


    @JsonProperty("count")
    private long counter;

    public Stat(){}

    public Stat(ProductRecommendation productRecommendation){
        this.productRecommendation = productRecommendation;
    }




}
