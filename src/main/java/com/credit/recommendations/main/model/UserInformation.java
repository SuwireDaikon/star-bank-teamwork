package com.credit.recommendations.main.model;

import com.credit.recommendations.main.model.dto.repository.UserProductTypeTransactionTypeDto;
import com.credit.recommendations.main.model.enums.ProductType;
import com.credit.recommendations.main.model.enums.TransactionType;
import com.credit.recommendations.main.repository.RecommendationsRepository;

import java.util.*;


public class UserInformation {

    //КЛЮЧ - пара (ТИП ПРОДУКТА, ТИП ТРАНЗАКЦИИ), ЗНАЧЕНИЕ - сумма всех транзакций по паре (ТИП ПРОДУКТА, ТИП ТРАНЗАКЦИИ)
    private final HashMap<UserProductTypeTransactionTypeDto, Integer> transactionSumMap = new HashMap<>();

    //КЛЮЧ - пара (ТИП ПРОДУКТА, ТИП ТРАНЗАКЦИИ), ЗНАЧЕНИЕ - количество транзакций по паре (ТИП ПРОДУКТА, ТИП ТРАНЗАКЦИИ)
    private final HashMap<UserProductTypeTransactionTypeDto, Integer> transactionCountMap = new HashMap<>();

    //Использованные типы продуктов
    private final Set<String> usedProductTypes = new HashSet<>();

    //Использованные типы транзакций
    private final Set<String> usedTransactionTypes = new HashSet<>();

    public UserInformation(UUID userId, RecommendationsRepository recommendationsRepository) {
        recommendationsRepository.getUserTransactionsInformationSum(userId)
                .forEach(u -> {
                            this.transactionCountMap.put(u.userProductTypeTransactionTypeDto(), u.count());
                            this.transactionSumMap.put(u.userProductTypeTransactionTypeDto(), u.amount());
                            this.usedProductTypes.add(u.userProductTypeTransactionTypeDto().productType());
                            this.usedTransactionTypes.add(u.userProductTypeTransactionTypeDto().TransactionType());
                        }
                );
    }

    //Возвращает количество всех транзакций, вне зависимости от типа транзакции, по типу продукта.
    public int getAllTransactionTypesCountByProductType(String productType) {
        return usedTransactionTypes.stream()
                .mapToInt(t -> transactionCountMap.getOrDefault(new UserProductTypeTransactionTypeDto(productType, t), 0))
                .sum();
    }

    public boolean isUsedProductType(String productType) {
        return usedProductTypes.contains(productType);
    }

    public int getSum(String productType, String transactionType) {
        //Если транзакций не найдено, возвращает 0
        return transactionSumMap.getOrDefault(new UserProductTypeTransactionTypeDto(productType, transactionType), 0);
    }

    public int getSum(ProductType productType, TransactionType transactionType) {
        return getSum(productType.name(), transactionType.name());
    }

    public boolean isUsedProductType(ProductType productName) {
        return isUsedProductType(productName.name());
    }
}
