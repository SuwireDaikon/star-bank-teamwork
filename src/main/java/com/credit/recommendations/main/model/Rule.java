package com.credit.recommendations.main.model;

import com.credit.recommendations.main.model.enums.QueryTypes;
import com.credit.recommendations.main.model.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;


import static com.credit.recommendations.main.model.enums.QueryTypes.*;

@Entity
public class Rule {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(nullable = false)
    private Long id;

    @Enumerated(EnumType.STRING)
    private QueryTypes query;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private List<String> arguments;
    private Boolean negate;

    @JsonIgnore //для избежания бесконечной рекурсии
    @ManyToOne
    @JoinTable(
            name = "recommendations_id_and_rules_id",
            joinColumns = @JoinColumn(name = "rule_id"),
            inverseJoinColumns = @JoinColumn(name = "product_recommendation_rule_id"))
    private ProductRecommendationRule productRecommendationRule;

//    private static final Logger logger = LoggerFactory.getLogger(Rule.class);

    private static final Map<QueryTypes, BiFunction<UserInformation, List<String>, Boolean>> functionMap = Map.of(
            USER_OF, Rule::checkUserOf
            , ACTIVE_USER_OF, Rule::checkActiveUserOf
            , TRANSACTION_SUM_COMPARE, Rule::compareTransactionSums
            , TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW, Rule::compareSumsDepostWithdraw
    );

    private static final Map<String, BiFunction<Integer, Integer, Boolean>> compareByStringOperatorMap = Map.of(
            ">", (a,b) -> a > b
            ,"<", (a,b) -> a < b
            ,"=", (a,b) -> a.intValue() == b.intValue()
            ,">=", (a,b) -> a >= b
            ,"<=", (a,b) -> a <= b
);


    public boolean check(UserInformation userInformation) {
//        logger.info("{},query = {}",arguments,query);
        return functionMap.get(query).apply(userInformation, arguments) ^ negate;
    }

 /**   Является пользователем продукта — USER_OF<br>
    Этот запрос проверяет, является ли пользователь, для которого ведется поиск рекомендаций, пользователем продукта X, где X — это первый аргумент запроса.<br>
    Напомним, что пользователь продукта X — этот пользователь, у которого есть хотя бы одна транзакция по продуктам данного типа X.*/
    private static boolean checkUserOf(UserInformation userInformation, List<String> args) {
        String productType = args.getFirst();
        return userInformation.isUsedProductType(productType);
    }

 /**   Является активным пользователем продукта — ACTIVE_USER_OF<br>
    Этот запрос проверяет, является ли пользователь, для которого ведется поиск рекомендаций, активным пользователем продукта X, где X — это первый аргумент запроса.<br>
    Активный пользователь продукта X — это пользователь, у которого есть хотя бы пять транзакций по продуктам данного типа X.*/
    private static boolean checkActiveUserOf(UserInformation userInformation, List<String> args) {
        String productType = args.getFirst();
        return userInformation.getAllTransactionTypesCountByProductType(productType) >= 5;
    }

    /**Этот запрос сравнивает сумму всех транзакций типа Y по продуктам типа X с некоторой константой C.<br>
    Где X — первый аргумент запроса, Y — второй аргумент запроса, а C — четвертый аргумент запроса.<br>
    Сама операция сравнения — O — может быть одной из пяти операций:<br>
     > — сумма строго больше числа C.<br>
     < — сумма строго меньше числа C.<br>
     = — сумма строго равна числу C.<br>
     >= — сумма больше или равна числу C.<br>
     <= — сумма меньше или равна числу C.*/
    private static boolean compareTransactionSums(UserInformation userInformation, List<String> args) {
        String productType = args.get(0);
        String transactionType = args.get(1);
        String operator = args.get(2);
        int constantNumber = Integer.parseInt(args.get(3));

        return compareByStringOperatorMap.get(operator).apply(userInformation.getSum(productType, transactionType), constantNumber);
    }

    /**Этот запрос сравнивает сумму всех транзакций типа DEPOSIT с суммой всех транзакций типа WITHDRAW по продукту X.<br>
    Где X — первый аргумент запроса, а операция сравнения — второй аргумент запроса.*/
    private static boolean compareSumsDepostWithdraw(UserInformation userInformation, List<String> args) {
        String productType = args.get(0);
        String operator = args.get(1);
        return compareByStringOperatorMap.get(operator).apply
                        (
                                userInformation.getSum(productType, TransactionType.DEPOSIT.name()),
                                userInformation.getSum(productType, TransactionType.WITHDRAW.name())
                        );
    }

    public QueryTypes getQuery() {
        return query;
    }
    public List<String> getArguments() {
        return arguments;
    }
    public Boolean getNegate() {
        return negate;
    }
    public ProductRecommendationRule getProductRecommendationRule() {
        return productRecommendationRule;
    }



    public void setQuery(QueryTypes query) {
        this.query = query;
    }
    public void setArguments(List<String> arguments) {
        this.arguments = arguments;
    }
    public void setNegate(Boolean negate) {
        this.negate = negate;
    }
    public void setProductRecommendationRule(ProductRecommendationRule productRecommendationRule) {
        this.productRecommendationRule = productRecommendationRule;
    }
}
