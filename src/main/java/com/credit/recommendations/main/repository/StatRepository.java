package com.credit.recommendations.main.repository;

import com.credit.recommendations.main.model.Stat;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface StatRepository extends JpaRepository<Stat, Long> {


    /**
     * Увеличивает счетчик на 1 в колонке count на указанный id, передающийся в списке
     * Приходящие id должны быть отсортированы от меньшего к большему для избежания deadlock
     */
    @Transactional
    @Modifying
    @Query(value = """
             UPDATE stat AS s
             SET counter = counter + 1
             FROM UNNEST(:ids) AS addUpList(id)
             WHERE s.product_recommendation_id = addUpList.id
            """, nativeQuery = true)
    void updateCounters(@Param("ids") Long[] ids);
}
