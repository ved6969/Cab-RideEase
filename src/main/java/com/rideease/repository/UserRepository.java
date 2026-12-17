package com.rideease.repository;

import com.rideease.model.User;
import java.util.List;
import java.util.Optional;

/** Persistence receives derived credentials only. Profile lookups never return credentials. */
public interface UserRepository {
    List<User> findAll();
    void save(User user);
    void update(User user);
    void register(Account account);
    Optional<Account> findAccountByEmail(String email);

    default Optional<User> findByEmail(String email) {
        return findAll().stream().filter(user -> user.email().equalsIgnoreCase(email.strip())).findFirst();
    }
}
