package com.rideease.controller;

import com.rideease.enums.Role;
import com.rideease.model.Customer;
import com.rideease.model.User;
import com.rideease.service.AuthService;
import java.awt.Component;
import java.util.function.Consumer;

public record AuthController(AuthService auth) {
    public void login(Component source, String email, char[] password, Role role, Consumer<User> success) {
        Tasks.run(source, () -> auth.login(email, password, role), success);
    }

    public void register(Component source, String name, String email, String phone,
                         char[] password, Consumer<Customer> success) {
        Tasks.run(source, () -> auth.registerCustomer(name, email, phone, password), success);
    }

    public void logout() {
        auth.logout();
    }
}
