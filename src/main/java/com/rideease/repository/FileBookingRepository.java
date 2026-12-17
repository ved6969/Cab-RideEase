package com.rideease.repository;

import com.rideease.enums.BookingStatus;
import com.rideease.enums.PaymentMethod;
import com.rideease.exception.BookingNotFoundException;
import com.rideease.exception.CabUnavailableException;
import com.rideease.exception.DriverUnavailableException;
import com.rideease.exception.InvalidBookingStatusException;
import com.rideease.model.Booking;
import com.rideease.model.Customer;
import com.rideease.model.Driver;
import com.rideease.model.ExtraService;
import com.rideease.model.Route;
import com.rideease.model.Vehicle;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class FileBookingRepository extends LocalFile<List<Booking>> implements BookingRepository {
    public FileBookingRepository() {
        this(DEFAULT_DIRECTORY);
    }

    public FileBookingRepository(Path directory) {
        super(directory, "bookings");
    }

    @Override
    public List<Booking> findAll() {
        return read();
    }

    @Override
    public void save(Booking booking) {
        change(bookings -> {
            if (booking.status() != BookingStatus.CONFIRMED) {
                throw new InvalidBookingStatusException("New bookings must be confirmed.");
            }
            for (Booking existing : bookings) {
                if (existing.id() == booking.id()) {
                    throw new InvalidBookingStatusException("Booking ID is already in use.");
                }
                if (existing.status() != BookingStatus.CONFIRMED) {
                    continue;
                }
                if (existing.vehicle().id() == booking.vehicle().id()) {
                    throw new CabUnavailableException("This vehicle is already assigned.");
                }
                if (existing.driver().id() == booking.driver().id()) {
                    throw new DriverUnavailableException("This driver is already assigned.");
                }
            }
            var result = new ArrayList<>(bookings);
            result.add(booking);
            return result;
        });
    }

    @Override
    public void updateStatus(long bookingId, BookingStatus status) {
        change(bookings -> {
            Booking stored = bookings.stream().filter(b -> b.id() == bookingId).findFirst()
                    .orElseThrow(() -> new BookingNotFoundException("Booking does not exist."));
            switch (status) {
                case CANCELLED -> stored.cancel();
                case COMPLETED -> stored.complete();
                case CONFIRMED -> throw new InvalidBookingStatusException("Cannot reconfirm a booking.");
            }
            return bookings;
        });
    }

    @Override
    List<Booking> initialData() {
        return List.of();
    }

    @Override
    List<Booking> decode(DataInputStream input) throws IOException {
        return Fields.readList(input, FileBookingRepository::readBooking);
    }

    @Override
    void encode(DataOutputStream output, List<Booking> data) throws IOException {
        Fields.writeList(output, data, FileBookingRepository::writeBooking);
    }

    // Store complete snapshots so that a receipt never depends on today's profiles or prices.
    private static void writeBooking(DataOutputStream out, Booking booking) throws IOException {
        out.writeLong(booking.id());
        Fields.writeUser(out, booking.customer());
        Vehicle vehicle = booking.vehicle();
        out.writeLong(vehicle.id());
        out.writeUTF(vehicle.vehicleNumber());
        out.writeUTF(vehicle.model());
        Fields.writeCategory(out, vehicle.category());
        Fields.writeDriver(out, booking.driver());
        Fields.writeLocation(out, booking.route().pickup());
        Fields.writeLocation(out, booking.route().drop());
        out.writeUTF(booking.route().distanceKm().toPlainString());
        out.writeInt(booking.passengers());
        Fields.writeList(out, booking.fare().extras(), Fields::writeExtra);
        out.writeUTF(booking.paymentMethod().name());
        out.writeUTF(booking.bookedAt().toString());
        out.writeUTF(booking.status().name());
    }

    private static Booking readBooking(DataInputStream in) throws IOException {
        long id = in.readLong();
        if (!(Fields.readUser(in) instanceof Customer customer)) {
            throw new IOException("Booking must belong to a customer");
        }
        // A vehicle must have been active when the booking was confirmed.
        Vehicle vehicle = new Vehicle(in.readLong(), in.readUTF(), in.readUTF(), Fields.readCategory(in), true);
        Driver driver = Fields.readDriver(in);
        Route route = new Route(Fields.readLocation(in), Fields.readLocation(in), new BigDecimal(in.readUTF()));
        int passengers = in.readInt();
        List<ExtraService> extras = Fields.readList(in, Fields::readExtra);
        PaymentMethod payment = PaymentMethod.valueOf(in.readUTF());
        Instant bookedAt = Instant.parse(in.readUTF());
        Booking booking = new Booking(id, customer, vehicle, driver, route, passengers, extras, payment, bookedAt);
        switch (BookingStatus.valueOf(in.readUTF())) {
            case CONFIRMED -> { }
            case CANCELLED -> booking.cancel();
            case COMPLETED -> booking.complete();
        }
        return booking;
    }
}
