package com.rideease.repository;

import com.rideease.model.User;
import com.rideease.util.PasswordHash;
import java.util.Objects;

/** Authentication-only record. Controllers and views receive the User projection. */
public record Account(User user, PasswordHash credential) {
    public Account {
        Objects.requireNonNull(user, "User");
        Objects.requireNonNull(credential, "Credential");
    }
}
