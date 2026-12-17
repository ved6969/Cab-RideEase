package com.rideease.model;

import com.rideease.enums.BookingStatus;
import com.rideease.enums.PaymentMethod;
import com.rideease.exception.CabUnavailableException;
import com.rideease.exception.DriverUnavailableException;
import com.rideease.exception.InvalidBookingStatusException;
import com.rideease.exception.PassengerLimitException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** One confirmed ride. Only its status can change after confirmation. */
public final class Booking {
    private final long id;
    private final Customer customer;
    private final Vehicle vehicle;
    private final Driver driver;
    private final int passengers;
    private final FareBreakdown fare;
    private final PaymentMethod paymentMethod;
    private final Instant bookedAt;
    private BookingStatus status = BookingStatus.CONFIRMED;

    public Booking(long id, Customer customer, Vehicle vehicle, Driver driver, Route route,
                   int passengers, List<ExtraService> extras, PaymentMethod paymentMethod,
                   Instant bookedAt) {
        ModelChecks.requireId(id);
        this.id = id;
        this.customer = Objects.requireNonNull(customer, "Customer");
        this.vehicle = Objects.requireNonNull(vehicle, "Vehicle");
        this.driver = Objects.requireNonNull(driver, "Driver");
        if (!vehicle.active()) {
            throw new CabUnavailableException("Choose an active vehicle.");
        }
        if (!driver.active()) {
            throw new DriverUnavailableException("Choose an active driver.");
        }
        Cab category = vehicle.category();
        if (!category.canSeat(passengers)) {
            throw new PassengerLimitException("Choose between 1 and " + category.capacity()
                    + " passengers for " + category.name() + ".");
        }
        this.passengers = passengers;
        this.fare = category.quote(route, extras);
        this.paymentMethod = Objects.requireNonNull(paymentMethod, "Payment method");
        this.bookedAt = Objects.requireNonNull(bookedAt, "Booking time");
    }

    public void complete() {
        finish(BookingStatus.COMPLETED);
    }

    public void cancel() {
        finish(BookingStatus.CANCELLED);
    }

    private void finish(BookingStatus next) {
        if (status != BookingStatus.CONFIRMED) {
            throw new InvalidBookingStatusException("Only a confirmed ride can be completed or cancelled.");
        }
        status = next;
    }

    public long id() {
        return id;
    }

    public Customer customer() {
        return customer;
    }

    public Vehicle vehicle() {
        return vehicle;
    }

    public Driver driver() {
        return driver;
    }

    public Route route() {
        return fare.route();
    }

    public int passengers() {
        return passengers;
    }

    public FareBreakdown fare() {
        return fare;
    }

    public PaymentMethod paymentMethod() {
        return paymentMethod;
    }

    public Instant bookedAt() {
        return bookedAt;
    }

    public BookingStatus status() {
        return status;
    }
}
