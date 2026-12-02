package com.credit.recommendations.main.model;

import com.credit.recommendations.main.model.dto.UserTransactionInformationDto;
import com.credit.recommendations.main.repository.RecommendationsRepository;

import java.util.*;
import java.util.stream.Collectors;


public class UserInformation {

    //Integer в базе данных
    private final Set<String> usedProductTypes;
    private final Map<String, Integer> depositSums  = new HashMap<>();
    private final Map<String, Integer> withdrawSums = new HashMap<>();

    public UserInformation(UUID userId, RecommendationsRepository recommendationsRepository) {
        List<UserTransactionInformationDto> transactionList = recommendationsRepository.getUserTransactionsInformation(userId);
        usedProductTypes = transactionList.stream().map(UserTransactionInformationDto::productType).collect(Collectors.toCollection(HashSet::new));

        for (UserTransactionInformationDto transaction : transactionList) {

            Map<String, Integer> target = switch (transaction.transactionType()) {
                case "DEPOSIT"  -> depositSums;
                case "WITHDRAW" -> withdrawSums;
                default -> null;
            };
            if (target != null) {
                target.merge(transaction.productType(), transaction.amount(), Integer::sum);
            }
        }
    }

    public boolean isUsedProductType(String productName) {
        return usedProductTypes.contains(productName);
    }

    //При отсутствии у пользователя транзакций по типу продукта, мапа depositSums.get(productName) вернет null
    public int getDepositSum(String productName) {
        return Optional.ofNullable(depositSums.get(productName)).orElse(0);
    }

    public int getWithdrawSum(String productName) {
        return Optional.ofNullable(withdrawSums.get(productName)).orElse(0);
    }
}
