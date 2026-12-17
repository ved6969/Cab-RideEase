package com.rideease.repository;

import com.rideease.model.Cab;
import com.rideease.model.Catalog;
import com.rideease.model.Driver;
import com.rideease.model.ExtraService;
import com.rideease.model.Location;
import com.rideease.model.Route;
import com.rideease.model.Vehicle;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class FileCatalogRepository extends LocalFile<Catalog> implements CatalogRepository {
    public FileCatalogRepository() {
        this(DEFAULT_DIRECTORY);
    }

    public FileCatalogRepository(Path directory) {
        super(directory, "catalog");
    }

    @Override
    public Catalog load() {
        return read();
    }

    @Override
    public void save(Catalog catalog) {
        change(previous -> catalog);
    }

    @Override
    public void update(java.util.function.UnaryOperator<Catalog> edit) {
        change(edit);
    }

    @Override
    Catalog initialData() {
        return SampleCatalog.create();
    }

    @Override
    void encode(DataOutputStream out, Catalog data) throws IOException {
        Fields.writeList(out, data.categories(), Fields::writeCategory);
        Fields.writeList(out, data.vehicles(), (stream, vehicle) -> {
            stream.writeLong(vehicle.id());
            stream.writeUTF(vehicle.vehicleNumber());
            stream.writeUTF(vehicle.model());
            stream.writeUTF(vehicle.category().name());
            stream.writeBoolean(vehicle.active());
        });
        Fields.writeList(out, data.drivers(), Fields::writeDriver);
        Fields.writeList(out, data.locations(), Fields::writeLocation);
        Fields.writeList(out, data.routes(), (stream, route) -> {
            stream.writeInt(route.pickup().id());
            stream.writeInt(route.drop().id());
            stream.writeUTF(route.distanceKm().toPlainString());
        });
        Fields.writeList(out, data.extras(), Fields::writeExtra);
    }

    @Override
    Catalog decode(DataInputStream in) throws IOException {
        List<Cab> categories = Fields.readList(in, Fields::readCategory);
        var byName = categories.stream().collect(Collectors.toMap(Cab::name, Function.identity()));
        List<Vehicle> vehicles = Fields.readList(in, stream -> new Vehicle(stream.readLong(),
                stream.readUTF(), stream.readUTF(), byName.get(stream.readUTF()), stream.readBoolean()));
        List<Driver> drivers = Fields.readList(in, Fields::readDriver);
        List<Location> locations = Fields.readList(in, Fields::readLocation);
        var byId = locations.stream().collect(Collectors.toMap(Location::id, Function.identity()));
        List<Route> routes = Fields.readList(in, stream -> new Route(byId.get(stream.readInt()),
                byId.get(stream.readInt()), new BigDecimal(stream.readUTF())));
        List<ExtraService> extras = Fields.readList(in, Fields::readExtra);
        return new Catalog(categories, vehicles, drivers, locations, routes, extras);
    }
}
