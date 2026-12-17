package com.rideease.model;

import com.rideease.enums.Role;
import com.rideease.exception.InvalidUserException;

/** Profile information only. Credentials stay outside the domain model. */
public abstract sealed class User permits Customer, Admin {
    private final long id;
    private final String name;
    private final String email;
    private final String phone;

    protected User(long id, String name, String email, String phone) {
        ModelChecks.requireId(id);
        if (name == null || name.isBlank()) {
            throw new InvalidUserException("Enter a name.");
        }
        if (email == null || !email.strip().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new InvalidUserException("Enter a valid email address.");
        }
        if (phone == null || !phone.strip().matches("[0-9]{10}")) {
            throw new InvalidUserException("Enter a 10-digit phone number.");
        }
        this.id = id;
        this.name = name.strip();
        this.email = email.strip();
        this.phone = phone.strip();
    }

    public long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public String phone() {
        return phone;
    }

    public abstract Role role();
}
