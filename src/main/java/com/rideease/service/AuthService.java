package com.rideease.service;

import com.rideease.enums.Role;
import com.rideease.exception.AuthenticationException;
import com.rideease.exception.AuthorizationException;
import com.rideease.exception.InvalidUserException;
import com.rideease.model.Admin;
import com.rideease.model.Booking;
import com.rideease.model.Customer;
import com.rideease.model.User;
import com.rideease.repository.Account;
import com.rideease.repository.UserRepository;
import com.rideease.util.PasswordHash;
import java.nio.CharBuffer;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.function.LongFunction;

/**
 * One instance per desktop session. Password arguments are consumed and cleared.
 * Run registration and login off the Swing event dispatch thread.
 */
public final class AuthService {
    private static final int MIN_PASSWORD_LENGTH = 15;
    private static final int MAX_PASSWORD_LENGTH = 128;
    private static final String LOGIN_FAILURE = "Check your email, password and selected role.";
    private final UserRepository users;
    private volatile User current;

    public AuthService(UserRepository users) {
        this.users = Objects.requireNonNull(users);
    }

    /**
     * Explicit local desktop mode. No identity is persisted and a configured admin
     * account always takes precedence over passwordless startup.
     */
    public static AuthService localAdmin(UserRepository users) {
        if (users.findAll().stream().anyMatch(Admin.class::isInstance)) {
            throw new AuthorizationException("An administrator is already configured. "
                    + "Run RideEase without --admin and sign in as Admin.");
        }
        AuthService session = new AuthService(users);
        session.current = new Admin(Long.MAX_VALUE, "Local admin", "local@rideease.invalid", "0000000000");
        return session;
    }

    public Customer registerCustomer(String name, String email, String phone, char[] password) {
        return register(id -> new Customer(id, name, email, phone), password);
    }

    // Only the local setup command can provision the first administrator.
    Admin provisionAdmin(String name, String email, String phone, char[] password) {
        return register(id -> new Admin(id, name, email, phone), password);
    }

    private <T extends User> T register(LongFunction<T> create, char[] password) {
        try {
            int length = lengthOf(password);
            if (length < MIN_PASSWORD_LENGTH || length > MAX_PASSWORD_LENGTH
                    || CharBuffer.wrap(password).codePoints().allMatch(Character::isWhitespace)) {
                throw new InvalidUserException("Use a password of 15 to 128 characters, not just spaces.");
            }
            long lastId = users.findAll().stream().mapToLong(User::id).max().orElse(0);
            T user = create.apply(Math.incrementExact(lastId));
            users.register(new Account(user, PasswordHash.create(password)));
            return user;
        } finally {
            clear(password);
        }
    }

    public synchronized User login(String email, char[] password, Role selectedRole) {
        current = null;
        try {
            int length = lengthOf(password);
            if (email == null || email.isBlank() || selectedRole == null
                    || length == 0 || length > MAX_PASSWORD_LENGTH) {
                throw new AuthenticationException(LOGIN_FAILURE);
            }
            Optional<Account> account = users.findAccountByEmail(email);
            if (account.isEmpty()) {
                // Do the same expensive derivation for unknown and passwordless profiles.
                PasswordHash.create(password);
                throw new AuthenticationException(LOGIN_FAILURE);
            }
            Account found = account.get();
            if (!found.credential().matches(password) || found.user().role() != selectedRole) {
                throw new AuthenticationException(LOGIN_FAILURE);
            }
            current = found.user();
            return current;
        } finally {
            clear(password);
        }
    }

    public Optional<User> currentUser() {
        return Optional.ofNullable(current);
    }

    public synchronized void logout() {
        current = null;
    }

    public Admin requireAdmin() {
        if (signedIn() instanceof Admin admin) {
            return admin;
        }
        throw new AuthorizationException("Administrator access required.");
    }

    public Customer requireCustomer() {
        if (signedIn() instanceof Customer customer) {
            return customer;
        }
        throw new AuthorizationException("Customer access required.");
    }

    public void requireBookingAccess(Booking booking) {
        User actor = signedIn();
        if (actor.role() != Role.ADMIN && actor.id() != booking.customer().id()) {
            throw new AuthorizationException("You cannot access this booking.");
        }
    }

    private User signedIn() {
        return currentUser().orElseThrow(() -> new AuthenticationException("Sign in first."));
    }

    private static int lengthOf(char[] password) {
        return password == null ? 0 : Character.codePointCount(password, 0, password.length);
    }

    private static void clear(char[] password) {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }
}
