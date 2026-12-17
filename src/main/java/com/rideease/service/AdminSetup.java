package com.rideease.service;

import com.rideease.exception.RideEaseException;
import com.rideease.repository.FileUserRepository;
import java.io.Console;
import java.util.Arrays;

/** First-run setup from a trusted local terminal. Takes no command-line secrets. */
public final class AdminSetup {
    private AdminSetup() {}

    public static void main(String[] args) {
        Console console = System.console();
        if (console == null || !console.isTerminal()) {
            System.err.println("Run admin setup in an interactive terminal.");
            return;
        }
        String name = console.readLine("Administrator name: ");
        String email = console.readLine("Email: ");
        String phone = console.readLine("10-digit phone: ");
        char[] password = console.readPassword("Password (15-128 characters): ");
        char[] confirmation = null;
        try {
            confirmation = console.readPassword("Confirm password: ");
            if (password == null || !Arrays.equals(password, confirmation)) {
                console.printf("Passwords did not match. No account was created.%n");
                return;
            }
            AuthService auth = new AuthService(new FileUserRepository());
            auth.provisionAdmin(name, email, phone, password);
            console.printf("Administrator created. You can now sign in as admin.%n");
        } catch (RideEaseException ex) {
            console.printf("Setup failed. %s%n", ex.getMessage());
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
            if (confirmation != null) {
                Arrays.fill(confirmation, '\0');
            }
        }
    }
}
