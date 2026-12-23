package com.credit.recommendations.main.model;

import com.credit.recommendations.main.model.dto.repository.UserProductTypeTransactionTypeDto;
import com.credit.recommendations.main.model.enums.ProductType;
import com.credit.recommendations.main.model.enums.TransactionType;
import com.credit.recommendations.main.repository.RecommendationsRepository;

import java.util.*;


public class UserInformation {

    private final HashMap<UserProductTypeTransactionTypeDto, Integer> transactionSumMap = new HashMap<>();
    private final Set<String> usedProductTypes = new HashSet<>();

    public UserInformation(UUID userId, RecommendationsRepository recommendationsRepository) {
        recommendationsRepository.getUserTransactionsInformationSum(userId)
                .forEach(u -> {
                            this.transactionSumMap.put(u.userProductTypeTransactionTypeDto(), u.amount());
                            this.usedProductTypes.add(u.userProductTypeTransactionTypeDto().productType());
                        }
                );
    }

    public boolean isUsedProductType(ProductType productName) {
        return usedProductTypes.contains(productName.name());
    }

    public int getSum(ProductType productType, TransactionType transactionType) {
        //Если транзакций не найдено, возвращает 0
        return transactionSumMap.getOrDefault(new UserProductTypeTransactionTypeDto(productType.name(), transactionType.name()), 0);
    }
}
