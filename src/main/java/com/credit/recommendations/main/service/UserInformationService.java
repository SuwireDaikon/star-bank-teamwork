package com.credit.recommendations.main.service;

import com.credit.recommendations.main.model.TransactionsInformation;
import com.credit.recommendations.main.model.dto.repository.UserIdsNamesInformation;
import com.credit.recommendations.main.repository.ReadOnlyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserInformationService {

    private final ReadOnlyRepository readOnlyRepository;

    public UserInformationService(ReadOnlyRepository readOnlyRepository) {
        this.readOnlyRepository = readOnlyRepository;
    }

    public TransactionsInformation getTransactionInformation(UUID userId) {
        return new TransactionsInformation(userId, readOnlyRepository);
    }

    public List<UserIdsNamesInformation> getUserSummariesByUsername(String username) {
        return readOnlyRepository.getUserSummariesInformation(username);
    }

    public void clearAllCaches() {
        readOnlyRepository.getCacheForUserSummariesInformation().invalidateAll();
        readOnlyRepository.getCacheForUserTransactionInformation().invalidateAll();
    }
}
