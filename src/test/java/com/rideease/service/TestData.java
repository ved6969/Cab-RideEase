package com.rideease.service;

import com.rideease.enums.Role;
import com.rideease.model.*;
import com.rideease.repository.*;
import java.io.IOException;
import java.nio.file.*;

public final class TestData implements AutoCloseable {
    public final Path dir = Files.createTempDirectory("rideease-case-");
    public final UserRepository users = new FileUserRepository(dir);
    public final CatalogRepository catalog = new FileCatalogRepository(dir);
    public final BookingRepository history = new FileBookingRepository(dir);
    public final AuthService auth = new AuthService(users);
    public final BookingService rides = new BookingService(auth, catalog, history);
    public final Customer rider;
    public final Admin owner;

    public TestData() throws IOException {
        rider = auth.registerCustomer("Rider", "customer@example.org", "0000000001", password());
        owner = auth.provisionAdmin("Owner", "admin@example.org", "0000000002", password());
        login(rider);
    }

    public char[] password() {
        return "test fixture passphrase".toCharArray();
    }

    public void login(User user) {
        auth.login(user.email(), password(), user.role());
    }

    public static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            if (type.isInstance(ex)) {
                return;
            }
            throw ex;
        }
        throw new AssertionError(type.getName());
    }

    @Override public void close() throws IOException {
        try (var files = Files.newDirectoryStream(dir)) {
            for (Path file : files) {
                Files.delete(file);
            }
        }
        Files.delete(dir);
    }
}
