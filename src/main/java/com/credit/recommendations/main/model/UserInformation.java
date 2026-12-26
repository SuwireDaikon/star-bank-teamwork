package com.credit.recommendations.main.model;

import com.credit.recommendations.main.model.dto.repository.UserProductTypeTransactionTypeDto;
import com.credit.recommendations.main.model.dto.repository.UserTransactionInformationDto;
import com.credit.recommendations.main.model.enums.ProductType;
import com.credit.recommendations.main.model.enums.TransactionType;
import com.credit.recommendations.main.repository.RecommendationsRepository;

import java.util.*;


public class UserInformation {

    //КЛЮЧ - пара (ТИП ПРОДУКТА, ТИП ТРАНЗАКЦИИ), ЗНАЧЕНИЕ - сумма всех транзакций по паре (ТИП ПРОДУКТА, ТИП ТРАНЗАКЦИИ)
    private final HashMap<UserProductTypeTransactionTypeDto, Integer> transactionSumMap = new HashMap<>();

    //КЛЮЧ - ТИП ПРОДУКТА, ЗНАЧЕНИЕ - количество транзакций по типу продукта
    private final HashMap<String, Integer>  everyTransactionCountByProductType = new HashMap<>();

    //Использованные типы продуктов
    private final Set<String> usedProductTypes = new HashSet<>();

    public UserInformation(UUID userId, RecommendationsRepository recommendationsRepository) {

        for(UserTransactionInformationDto u : recommendationsRepository.getUserTransactionsInformationSum(userId)){
            UserProductTypeTransactionTypeDto k = u.userProductTypeTransactionTypeDto();
            this.transactionSumMap.put(k, u.amount());
            this.usedProductTypes.add(k.productType());
            this.everyTransactionCountByProductType.merge(k.productType(), u.count(), Integer::sum);
        }
    }

    //Возвращает количество всех транзакций, вне зависимости от типа транзакции, по типу продукта.
    public int getTotalTransactionsCountByProductType(String productType) {
        return everyTransactionCountByProductType.getOrDefault(productType, 0);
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
