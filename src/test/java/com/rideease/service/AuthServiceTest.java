package com.rideease.service;

import com.rideease.enums.Role;
import com.rideease.exception.*;
import com.rideease.model.*;
import com.rideease.repository.FileUserRepository;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;
import java.util.zip.CRC32;

public final class AuthServiceTest {
    private static final String SAMPLE = "a fictional test phrase";

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("rideease-auth-");
        try {
            Path file = dir.resolve("profiles.dat");
            writeLegacy(file);
            FileUserRepository users = new FileUserRepository(dir);
            byte[] beforeLocal = Files.readAllBytes(file);
            AuthService direct = AuthService.localAdmin(users);
            assert direct.requireAdmin().role() == Role.ADMIN;
            assert Arrays.equals(beforeLocal, Files.readAllBytes(file));
            direct.logout();
            expect(AuthenticationException.class, direct::requireAdmin);
            AuthService auth = new AuthService(users);
            assert users.findAll().getFirst().id() == 7;
            expect(AuthenticationException.class, () -> auth.login("old@example.org", pass(), Role.CUSTOMER));
            expect(InvalidUserException.class, () ->
                    auth.registerCustomer("A", "old@example.org", "1111111111", pass()));
            expect(InvalidUserException.class, () ->
                    auth.registerCustomer("A", "a@example.org", "1111111111", "short".toCharArray()));
            char[] supplied = pass();
            Customer customer = auth.registerCustomer("Rider", "A@example.org", "1111111111", supplied);
            assert supplied[0] == 0 && customer.id() == 8;
            Admin admin = auth.provisionAdmin("Owner", "owner@example.org", "2222222222", pass());
            expect(AuthorizationException.class, () -> AuthService.localAdmin(users));
            assert users.findAll().size() == 3 && auth.currentUser().isEmpty();
            assert users.findAccountByEmail("old@example.org").isEmpty();
            assert !new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1).contains(SAMPLE);
            assert !Arrays.equals(users.findAccountByEmail(customer.email()).orElseThrow().credential().encode(),
                    users.findAccountByEmail(admin.email()).orElseThrow().credential().encode());
            expect(InvalidUserException.class, () -> auth.provisionAdmin("B", "b@example.org", "3333333333", pass()));
            expect(InvalidUserException.class, () -> auth.registerCustomer("A", "a@example.org", "1111111111", pass()));
            users.update(new Customer(8, "Updated", customer.email(), customer.phone()));
            AuthService next = new AuthService(new FileUserRepository(dir));
            expect(AuthenticationException.class, next::requireAdmin);
            next.login(" a@EXAMPLE.ORG ", pass(), Role.CUSTOMER);
            assert next.requireCustomer().name().equals("Updated");
            expect(AuthorizationException.class, next::requireAdmin);
            expect(AuthenticationException.class, () -> next.login(customer.email(), pass(), Role.ADMIN));
            assert next.currentUser().isEmpty();
            expect(AuthenticationException.class, () -> next.login(admin.email(), "wrong".toCharArray(), Role.ADMIN));
            expect(AuthenticationException.class, () -> next.login("unknown@example.org", pass(), Role.ADMIN));
            next.login(admin.email(), pass(), Role.ADMIN);
            assert next.requireAdmin().id() == admin.id();
            expect(AuthorizationException.class, next::requireCustomer);
            next.logout();
            expect(AuthenticationException.class, next::requireAdmin);
            System.out.println("Passed: migration, registration, derived credentials, role checks and logout.");
        } finally {
            Files.deleteIfExists(dir.resolve("profiles.dat"));
            Files.deleteIfExists(dir.resolve("profiles.dat.lock"));
            Files.delete(dir);
        }
    }

    private static char[] pass() {
        return SAMPLE.toCharArray();
    }

    private static void writeLegacy(Path file) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(bytes)) {
            out.writeUTF("RideEase/profiles/1");
            out.writeInt(1);
            out.writeUTF("CUSTOMER");
            out.writeLong(7);
            out.writeUTF("Legacy");
            out.writeUTF("old@example.org");
            out.writeUTF("0000000001");
            CRC32 crc = new CRC32();
            crc.update(bytes.toByteArray());
            out.writeInt((int) crc.getValue());
        }
        Files.write(file, bytes.toByteArray());
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable work) {
        try {
            work.run();
        } catch (RuntimeException ex) {
            if (type.isInstance(ex)) {
                return;
            }
            throw ex;
        }
        throw new AssertionError(type.getName());
    }
}
