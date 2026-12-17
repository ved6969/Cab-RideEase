package com.rideease.service;

import com.rideease.enums.BookingStatus;
import com.rideease.model.Booking;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record RevenueReport(BigDecimal total, int completed, Map<String, BigDecimal> revenue,
                            Map<String, Integer> rides) {
    public static RevenueReport since(List<Booking> bookings, Instant bookedSince) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        int count = 0;
        var revenue = new HashMap<String, BigDecimal>();
        var rides = new HashMap<String, Integer>();
        for (Booking booking : bookings) {
            if (booking.status() == BookingStatus.COMPLETED && !booking.bookedAt().isBefore(bookedSince)) {
                String name = booking.vehicle().category().name();
                BigDecimal amount = booking.fare().total();
                revenue.merge(name, amount, BigDecimal::add);
                rides.merge(name, 1, Integer::sum);
                total = total.add(amount);
                count++;
            }
        }
        return new RevenueReport(total, count, Map.copyOf(revenue), Map.copyOf(rides));
    }
}
