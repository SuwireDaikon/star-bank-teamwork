package com.credit.recommendations.main.repository;

import com.credit.recommendations.main.model.ProductRecommendation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ProductRecommendationRepository extends JpaRepository<ProductRecommendation, Long> {

    //Для того чтобы подтягивал правила вместе с рекомендациями
    @EntityGraph(attributePaths = "recommendationRules")
    List<ProductRecommendation> findAll();
}
