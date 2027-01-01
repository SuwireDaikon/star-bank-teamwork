package com.credit.recommendations.main.repository;

import com.credit.recommendations.main.model.dto.repository.UserIdsNamesInformation;
import com.credit.recommendations.main.model.dto.repository.UserProductTypeTransactionTypeDto;
import com.credit.recommendations.main.model.dto.repository.UserTransactionInformationDto;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

//Ссылки на гайды jdbcTemplate
//https://spring.io/guides/gs/relational-data-access
//https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/jdbc/core/JdbcTemplate.html
//Caffeine
//https://www.javadoc.io/doc/com.github.ben-manes.caffeine/caffeine/latest/com.github.benmanes.caffeine/com/github/benmanes/caffeine/cache/package-summary.html

/**
 * Репозиторий для H2 БД в которой содержатся<br>
 * Информация по продуктам ID ТИП ИМЯ<br>
 * Информация по транзакциям ID, ID ПРОДУКТА, ID ПОЛЬЗОВАТЕЛЯ, ТИП, СУММА<br>
 * Информация по пользователям ID, USERNAME, ИМЯ, ФАМИЛИЯ
 * Информация по координатам
 *
 */

@Repository
public class ReadOnlyRepository {
    private final JdbcTemplate jdbcTemplate;

    public ReadOnlyRepository(@Qualifier("recommendationsJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    private final Cache<UUID, List<UserTransactionInformationDto>> cacheForUserTransactionInformation = Caffeine.newBuilder().maximumSize(200).build();

    /**
     * @Return возвращает DTO объекты содержащие<br>
     * 1)Тип продукта DEBIT, CREDIT...<br>
     * 2)Тип транзакции DEPOSIT, WITHDRAW<br>
     * 3)Сумма всех начислений по паре тип продукта - тип транзакции<br>
     * 4)Количество транзакций по паре тип продукта - тип транзакции<br>
     * Может содержать древний кеш, рассчитан на неизменяемую базу данных
     */
    public List<UserTransactionInformationDto> getUserTransactionsInformationSum(UUID userId) {
        return cacheForUserTransactionInformation.get(userId, id ->
                jdbcTemplate.query("""
                                SELECT
                                p.TYPE AS product_type
                                , t.TYPE AS transaction_type
                                , SUM(t.AMOUNT) AS total_amount
                                , COUNT(*) AS transaction_count
                                FROM TRANSACTIONS t
                                JOIN products p ON p.id = t.PRODUCT_ID
                                WHERE t.USER_ID = ?
                                GROUP BY p.TYPE, t.TYPE""",
                        (r, _) -> new UserTransactionInformationDto(new UserProductTypeTransactionTypeDto(
                                r.getString("product_type"), r.getString("transaction_type"))
                                , r.getInt("total_amount")
                                , r.getInt("transaction_count")
                        )
                        , id)
        );
    }

    private final Cache<String, List<UserIdsNamesInformation>> cacheForUserSummariesInformation = Caffeine.newBuilder().maximumSize(25).build();

    /**
     * @Return возвращает DTO объекты содержащие
     * UUID пользователя
     * Имя пользователя
     * Фамилию пользователя
     */

    public List<UserIdsNamesInformation> getUserSummariesInformation(String username) {
        return cacheForUserSummariesInformation.get(username, uname ->
                jdbcTemplate.query("""
                                SELECT id, first_name, last_name
                                FROM users
                                WHERE username = ?""",
                        (r, _) -> new UserIdsNamesInformation(
                                UUID.fromString(r.getString("id"))
                                , r.getString("first_name")
                                , r.getString("last_name")
                        )
                        , uname));
    }


    //Доступ к кешу
    public Cache<UUID, List<UserTransactionInformationDto>> getCacheForUserTransactionInformation() {
        return cacheForUserTransactionInformation;
    }

    public Cache<String, List<UserIdsNamesInformation>> getCacheForUserSummariesInformation() {
        return cacheForUserSummariesInformation;
    }
}