package com.credit.recommendations.main.model.dto.repository;

import java.util.Objects;
import java.util.UUID;

public record UserIdsNamesInformation(UUID userId, String firstName, String LastName) {

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserIdsNamesInformation that = (UserIdsNamesInformation) o;
        return Objects.equals(userId, that.userId) && Objects.equals(LastName, that.LastName) && Objects.equals(firstName, that.firstName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, firstName, LastName);
    }
}
