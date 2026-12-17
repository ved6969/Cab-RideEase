package com.rideease.controller;

import com.rideease.service.AdminService;
import java.awt.Component;
import java.util.function.Consumer;

public record AdminController(AdminService service) {
    public void load(Component parent, Consumer<AdminService.Data> show) {
        Tasks.run(parent, service::load, show);
    }

    public void edit(Component parent, Consumer<AdminService> change, Runnable success) {
        Tasks.run(parent, () -> {
            change.accept(service);
            return true;
        }, ignored -> success.run());
    }
}
