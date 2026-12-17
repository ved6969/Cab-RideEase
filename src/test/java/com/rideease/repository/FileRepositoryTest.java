package com.rideease.repository;

import com.rideease.enums.BookingStatus;
import com.rideease.enums.PaymentMethod;
import com.rideease.enums.Role;
import com.rideease.exception.BookingNotFoundException;
import com.rideease.exception.CabUnavailableException;
import com.rideease.exception.DriverUnavailableException;
import com.rideease.exception.InvalidBookingStatusException;
import com.rideease.exception.InvalidLocationException;
import com.rideease.exception.InvalidUserException;
import com.rideease.exception.StorageException;
import com.rideease.model.Admin;
import com.rideease.model.Booking;
import com.rideease.model.Catalog;
import com.rideease.model.Customer;
import com.rideease.model.Sedan;
import com.rideease.model.Tariff;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Run with -ea. All data goes in a unique temporary directory. */
public final class FileRepositoryTest {
    private static final Customer RIDER = new Customer(1, "Jos\u00e9, A.", "ride@example.org", "0000000001");
    private static final Instant TIME = Instant.parse("2026-12-17T11:22:33.123456789Z");

    public static void main(String[] args) throws IOException {
        if (!FileRepositoryTest.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Run FileRepositoryTest with -ea.");
        }
        Path dir = Files.createTempDirectory("rideease-test-");
        try {
            profiles(dir);
            Catalog sample = catalog(dir);
            bookings(dir, sample);
            failedWrites(dir);
            corruptFile(dir);
            System.out.println("Passed: profiles, catalog, booking history, assignments, failed saves and corruption.");
        } finally {
            try (var files = Files.newDirectoryStream(dir)) {
                for (Path file : files) {
                    Files.delete(file);
                }
            }
            Files.delete(dir);
        }
    }

    private static void profiles(Path dir) {
        UserRepository users = new FileUserRepository(dir);
        assert users.findAll().isEmpty();
        users.save(RIDER);
        users.save(new Admin(2, "Admin", "admin@example.org", "0000000002"));
        expect(InvalidUserException.class, () -> users.save(RIDER));
        expect(InvalidUserException.class, () ->
                users.save(new Customer(3, "Other", "RIDE@example.org", "0000000003")));
        expect(InvalidUserException.class, () ->
                users.update(new Admin(1, "Admin", RIDER.email(), RIDER.phone())));
        users.update(new Customer(1, "Renamed", RIDER.email(), RIDER.phone()));
        UserRepository reopened = new FileUserRepository(dir);
        assert reopened.findAll().size() == 2;
        assert reopened.findByEmail("ADMIN@example.org").orElseThrow().role() == Role.ADMIN;
        assert reopened.findByEmail(RIDER.email()).orElseThrow().name().equals("Renamed");
    }

    private static Catalog catalog(Path dir) {
        CatalogRepository repo = new FileCatalogRepository(dir);
        Catalog sample = repo.load();
        assert sample.categories().size() == 4 && sample.routes().size() == 45;
        assert sample.vehicles().size() == 4 && sample.drivers().size() == 4;
        assert sample.locations().size() == 10 && sample.extras().size() == 2;
        for (int a = 1; a <= 10; a++) {
            for (int b = a + 1; b <= 10; b++) {
                assert sample.route(a, b).reversed().equals(sample.route(b, a));
            }
        }
        expect(InvalidLocationException.class, () -> sample.route(1, 1));
        expect(InvalidLocationException.class, () -> sample.route(1, 99));
        repo.save(sample);
        Catalog reopened = new FileCatalogRepository(dir).load();
        assert reopened.routes().equals(sample.routes());
        assert reopened.extras().equals(sample.extras());
        assert reopened.drivers().equals(sample.drivers());
        for (int i = 0; i < 4; i++) {
            assert reopened.categories().get(i).tariff().equals(sample.categories().get(i).tariff());
            assert reopened.vehicles().get(i).category() == reopened.categories().get(i);
        }
        return reopened;
    }

    private static Booking ride(long id, Catalog catalog, int vehicle, int driver) {
        return new Booking(id, RIDER, catalog.vehicles().get(vehicle), catalog.drivers().get(driver),
                catalog.route(5, 1), 2, catalog.extras(), PaymentMethod.UPI_DEMO, TIME);
    }

    private static void bookings(Path dir, Catalog catalog) {
        BookingRepository repo = new FileBookingRepository(dir);
        assert repo.findAll().isEmpty();
        Booking first = ride(1, catalog, 1, 0);
        repo.save(first);
        first.cancel();
        expect(InvalidBookingStatusException.class, () -> repo.save(ride(1, catalog, 2, 1)));
        expect(CabUnavailableException.class, () -> repo.save(ride(2, catalog, 1, 1)));
        expect(DriverUnavailableException.class, () -> repo.save(ride(2, catalog, 2, 0)));

        var categories = new ArrayList<>(catalog.categories());
        categories.set(1, new Sedan(4, new Tariff(BigDecimal.valueOf(80), BigDecimal.valueOf(16))));
        new FileCatalogRepository(dir).save(new Catalog(categories, catalog.vehicles(), catalog.drivers(),
                catalog.locations(), catalog.routes(), catalog.extras()));
        Catalog updated = new FileCatalogRepository(dir).load();
        BookingRepository reopened = new FileBookingRepository(dir);
        Booking stored = reopened.findById(1).orElseThrow();
        assert stored.status() == BookingStatus.CONFIRMED;
        assert stored.bookedAt().equals(TIME) && stored.paymentMethod() == PaymentMethod.UPI_DEMO;
        assert stored.customer().name().equals(RIDER.name());
        assert stored.route().equals(catalog.route(5, 1));
        assert stored.driver().equals(catalog.drivers().getFirst());
        assert stored.fare().extras().equals(catalog.extras());
        assert stored.fare().total().equals(new BigDecimal("395.00"));
        assert reopened.findByCustomer(2).isEmpty();

        reopened.update(first);
        expect(InvalidBookingStatusException.class, () -> repo.updateStatus(1, BookingStatus.COMPLETED));
        expect(BookingNotFoundException.class, () -> repo.updateStatus(99, BookingStatus.CANCELLED));
        repo.save(ride(2, updated, 1, 0));
        repo.updateStatus(2, BookingStatus.COMPLETED);
        repo.save(ride(3, updated, 1, 0));
        List<Booking> history = new FileBookingRepository(dir).findByCustomer(1);
        assert history.size() == 3;
        assert history.get(0).status() == BookingStatus.CANCELLED;
        assert history.get(1).status() == BookingStatus.COMPLETED;
        assert history.get(2).status() == BookingStatus.CONFIRMED;
        assert history.get(1).fare().total().equals(new BigDecimal("445.00"));
    }

    private static void failedWrites(Path dir) throws IOException {
        Path file = dir.resolve("bookings.dat");
        byte[] original = Files.readAllBytes(file);
        BookingRepository repo = new FileBookingRepository(dir);
        try (var channel = FileChannel.open(dir.resolve("bookings.dat.lock"), StandardOpenOption.WRITE);
             var held = channel.lock()) {
            assert held.isValid();
            expect(StorageException.class, () -> repo.updateStatus(3, BookingStatus.CANCELLED));
        }
        assert Arrays.equals(original, Files.readAllBytes(file));
        assert repo.findById(3).orElseThrow().status() == BookingStatus.CONFIRMED;

        // Exceed DataOutputStream.writeUTF's field limit after reading a valid profile file.
        Path profiles = dir.resolve("profiles.dat");
        byte[] before = Files.readAllBytes(profiles);
        UserRepository users = new FileUserRepository(dir);
        Customer oversized = new Customer(1, "x".repeat(70000), RIDER.email(), RIDER.phone());
        expect(StorageException.class, () -> users.update(oversized));
        assert Arrays.equals(before, Files.readAllBytes(profiles));
        assert users.findAll().size() == 2;
        try (var files = Files.list(dir)) {
            assert files.noneMatch(path -> path.toString().endsWith(".tmp"));
        }
    }

    private static void corruptFile(Path dir) throws IOException {
        Path file = dir.resolve("bookings.dat");
        byte[] damaged = Files.readAllBytes(file);
        damaged[damaged.length / 2] ^= 1;
        Files.write(file, damaged);
        BookingRepository repo = new FileBookingRepository(dir);
        expect(StorageException.class, repo::findAll);
        expect(StorageException.class, () -> repo.updateStatus(3, BookingStatus.CANCELLED));
        assert Arrays.equals(damaged, Files.readAllBytes(file));
        Files.write(file, new byte[0]);
        expect(StorageException.class, repo::findAll);
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            if (type.isInstance(ex)) {
                return;
            }
            throw new AssertionError("Expected " + type.getSimpleName(), ex);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
