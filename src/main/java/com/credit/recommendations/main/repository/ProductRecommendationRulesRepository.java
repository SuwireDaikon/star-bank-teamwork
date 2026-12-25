package com.credit.recommendations.main.repository;

import com.credit.recommendations.main.model.ProductRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductRecommendationRulesRepository extends JpaRepository<ProductRecommendation, Long> {

}
