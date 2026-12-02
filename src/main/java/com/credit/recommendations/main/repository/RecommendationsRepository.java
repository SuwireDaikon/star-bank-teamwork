package com.credit.recommendations.main.repository;

import com.credit.recommendations.main.model.dto.UserTransactionInformationDto;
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

    public RecommendationsRepository(@Qualifier("recommendationsJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<UserTransactionInformationDto> getUserTransactionsInformation(UUID userId) {
       return jdbcTemplate.query("SELECT t.amount, p.TYPE AS product_type" +
                        ", t.TYPE AS transaction_type" +
                        " FROM TRANSACTIONS t JOIN products p ON p.id = t.PRODUCT_ID WHERE t.USER_ID = ?",
                (r, _) -> new UserTransactionInformationDto(
                        r.getInt("amount"),
                        r.getString("product_type"),
                        r.getString("transaction_type"))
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