package com.rideease.repository;

import com.rideease.enums.Role;
import com.rideease.model.Admin;
import com.rideease.model.Cab;
import com.rideease.model.Customer;
import com.rideease.model.Driver;
import com.rideease.model.ExtraService;
import com.rideease.model.Location;
import com.rideease.model.Luxury;
import com.rideease.model.Mini;
import com.rideease.model.SUV;
import com.rideease.model.Sedan;
import com.rideease.model.Tariff;
import com.rideease.model.User;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Explicit file fields. Always reconstruct through the validating model constructors. */
final class Fields {
    private Fields() {}

    @FunctionalInterface
    interface Reader<T> {
        T read(DataInputStream input) throws IOException;
    }

    @FunctionalInterface
    interface Writer<T> {
        void write(DataOutputStream output, T value) throws IOException;
    }

    static <T> List<T> readList(DataInputStream in, Reader<T> reader) throws IOException {
        int count = in.readInt();
        if (count < 0 || count > in.available()) {
            throw new IOException("Invalid record count");
        }
        List<T> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            result.add(reader.read(in));
        }
        return List.copyOf(result);
    }

    static <T> void writeList(DataOutputStream out, List<T> values, Writer<T> writer) throws IOException {
        out.writeInt(values.size());
        for (T value : values) {
            writer.write(out, value);
        }
    }

    static void writeUser(DataOutputStream out, User user) throws IOException {
        out.writeUTF(user.role().name());
        out.writeLong(user.id());
        out.writeUTF(user.name());
        out.writeUTF(user.email());
        out.writeUTF(user.phone());
    }

    static User readUser(DataInputStream in) throws IOException {
        Role role = Role.valueOf(in.readUTF());
        long id = in.readLong();
        String name = in.readUTF();
        String email = in.readUTF();
        String phone = in.readUTF();
        return switch (role) {
            case CUSTOMER -> new Customer(id, name, email, phone);
            case ADMIN -> new Admin(id, name, email, phone);
        };
    }

    static void writeCategory(DataOutputStream out, Cab cab) throws IOException {
        out.writeUTF(cab.name());
        out.writeInt(cab.capacity());
        out.writeUTF(cab.tariff().baseFare().toPlainString());
        out.writeUTF(cab.tariff().pricePerKm().toPlainString());
    }

    static Cab readCategory(DataInputStream in) throws IOException {
        String name = in.readUTF();
        int capacity = in.readInt();
        Tariff tariff = new Tariff(new BigDecimal(in.readUTF()), new BigDecimal(in.readUTF()));
        return switch (name) {
            case "Mini" -> new Mini(capacity, tariff);
            case "Sedan" -> new Sedan(capacity, tariff);
            case "SUV" -> new SUV(capacity, tariff);
            case "Luxury" -> new Luxury(capacity, tariff);
            default -> throw new IOException("Unknown cab category");
        };
    }

    static void writeDriver(DataOutputStream out, Driver driver) throws IOException {
        out.writeLong(driver.id());
        out.writeUTF(driver.name());
        out.writeUTF(driver.phone());
        out.writeUTF(driver.licenseNumber());
        out.writeBoolean(driver.active());
    }

    static Driver readDriver(DataInputStream in) throws IOException {
        return new Driver(in.readLong(), in.readUTF(), in.readUTF(), in.readUTF(), in.readBoolean());
    }

    static void writeLocation(DataOutputStream out, Location location) throws IOException {
        out.writeInt(location.id());
        out.writeUTF(location.name());
    }

    static Location readLocation(DataInputStream in) throws IOException {
        return new Location(in.readInt(), in.readUTF());
    }

    static void writeExtra(DataOutputStream out, ExtraService extra) throws IOException {
        out.writeInt(extra.id());
        out.writeUTF(extra.name());
        out.writeUTF(extra.price().toPlainString());
    }

    static ExtraService readExtra(DataInputStream in) throws IOException {
        return new ExtraService(in.readInt(), in.readUTF(), new BigDecimal(in.readUTF()));
    }
}
