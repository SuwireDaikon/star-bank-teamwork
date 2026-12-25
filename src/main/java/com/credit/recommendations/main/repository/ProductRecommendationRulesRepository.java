package com.credit.recommendations.main.repository;

import com.credit.recommendations.main.model.ProductRecommendationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductRecommendationRulesRepository extends JpaRepository<ProductRecommendationRule, Long> {

}
