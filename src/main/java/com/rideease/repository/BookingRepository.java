package com.rideease.repository;

import com.rideease.enums.BookingStatus;
import com.rideease.model.Booking;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    List<Booking> findAll();
    void save(Booking booking);
    void updateStatus(long bookingId, BookingStatus status);

    /** Only status may change. The original booking details are retained. */
    default void update(Booking booking) {
        updateStatus(booking.id(), booking.status());
    }

    default Optional<Booking> findById(long id) {
        return findAll().stream().filter(b -> b.id() == id).findFirst();
    }

    default List<Booking> findByCustomer(long customerId) {
        return findAll().stream().filter(b -> b.customer().id() == customerId).toList();
    }
}
