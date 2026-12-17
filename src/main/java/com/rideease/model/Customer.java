package com.rideease.model;

import com.rideease.enums.Role;

public final class Customer extends User {
    public Customer(long id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    @Override
    public Role role() {
        return Role.CUSTOMER;
    }
}
