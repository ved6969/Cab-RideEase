package com.rideease.controller;

import com.rideease.service.BookingService;
import com.rideease.enums.PaymentMethod;
import com.rideease.model.*;
import com.rideease.service.RideOptions;
import java.awt.Component;
import java.util.function.Consumer;

public record BookingController(BookingService service) {
    public void confirm(Component parent, Vehicle car, int count, FareBreakdown fare, PaymentMethod payment,
                        Consumer<Booking> done) {
        Tasks.run(parent, () -> service.confirm(car, count, fare, payment), done);
    }

    public void history(Component parent, Consumer<java.util.List<Booking>> done) {
        Tasks.run(parent, service::history, done);
    }

    public void transition(Component parent, long id, com.rideease.enums.BookingStatus status, Runnable done) {
        Tasks.run(parent, () -> {
            service.transition(id, status);
            return id;
        }, ignored -> done.run());
    }

    public void search(Component parent, Consumer<RideOptions> ready) {
        Tasks.run(parent, service::options, ready);
    }
}
