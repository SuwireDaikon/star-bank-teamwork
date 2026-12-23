package com.credit.recommendations.main.repository;

import com.credit.recommendations.main.model.dto.repository.UserProductTypeTransactionTypeDto;
import com.credit.recommendations.main.model.dto.repository.UserTransactionInformationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

//Ссылки на гайды
//https://spring.io/guides/gs/relational-data-access
//https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/jdbc/core/JdbcTemplate.html

@Repository
public class RecommendationsRepository {
    private final JdbcTemplate jdbcTemplate;
    private static final Logger logger = LoggerFactory.getLogger(RecommendationsRepository.class);

    public RecommendationsRepository(@Qualifier("recommendationsJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<UserTransactionInformationDto> getUserTransactionsInformationSum(UUID userId) {
        logger.info("Выполняется запрос в БД - getUserTransactionsInformationSumMap(UUID {})",userId);
        return jdbcTemplate.query("SELECT sum(t.AMOUNT) AS total_amount, p.TYPE AS product_type, t.TYPE AS transaction_type " +
                       "FROM TRANSACTIONS t JOIN products p ON p.id = t.PRODUCT_ID \n" +
                       "WHERE t.USER_ID = ? GROUP BY p.Type , t.Type",
                (r, _) -> new UserTransactionInformationDto(new UserProductTypeTransactionTypeDto(
                        r.getString("product_type"), r.getString("transaction_type"))
                , r.getInt("total_amount")
                )
                , userId);


    }


/* //Пример запроса
   public int getRandomTransactionAmount(UUID user) {
   Integer result = jdbcTemplate.queryForObject(
                  "SELECT amount FROM transactions t WHERE t.user_id = ? LIMIT 1",
                  Integer.class,
                 user);
        return result != null ? result : 0;
  }
 */
}