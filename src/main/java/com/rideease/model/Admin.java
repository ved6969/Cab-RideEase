package com.rideease.model;

import com.rideease.enums.Role;

public final class Admin extends User {
    public Admin(long id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    @Override
    public Role role() {
        return Role.ADMIN;
    }
}
