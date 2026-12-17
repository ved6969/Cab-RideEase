-- Offline MySQL 8.0.16+ design for an empty, explicitly selected schema.
-- No database selection, account creation or destructive reset statements.

CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('CUSTOMER', 'ADMIN') NOT NULL DEFAULT 'CUSTOMER'
) ENGINE=InnoDB;

CREATE TABLE cab_types (
    type_id INT PRIMARY KEY AUTO_INCREMENT,
    type_name VARCHAR(40) NOT NULL UNIQUE,
    capacity SMALLINT NOT NULL CHECK (capacity > 0),
    base_fare DECIMAL(10,2) NOT NULL CHECK (base_fare >= 0),
    price_per_km DECIMAL(10,2) NOT NULL CHECK (price_per_km >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE cabs (
    cab_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type_id INT NOT NULL,
    vehicle_number VARCHAR(20) NOT NULL UNIQUE,
    model VARCHAR(80) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (type_id) REFERENCES cab_types (type_id)
) ENGINE=InnoDB;

CREATE TABLE drivers (
    driver_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    license_number VARCHAR(30) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE locations (
    location_id INT PRIMARY KEY AUTO_INCREMENT,
    location_name VARCHAR(100) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE routes (
    route_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    location_a INT NOT NULL,
    location_b INT NOT NULL,
    distance_km DECIMAL(7,2) NOT NULL CHECK (distance_km > 0),
    CHECK (location_a < location_b),
    UNIQUE (location_a, location_b),
    FOREIGN KEY (location_a) REFERENCES locations (location_id),
    FOREIGN KEY (location_b) REFERENCES locations (location_id)
) ENGINE=InnoDB;

CREATE TABLE extra_services (
    service_id INT PRIMARY KEY AUTO_INCREMENT,
    service_name VARCHAR(60) NOT NULL UNIQUE,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE bookings (
    booking_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    cab_id BIGINT NOT NULL,
    driver_id BIGINT NOT NULL,
    pickup_id INT NOT NULL,
    drop_id INT NOT NULL,
    -- Preserve direction and link the pair to the same route in either direction.
    location_a INT GENERATED ALWAYS AS (LEAST(pickup_id, drop_id)) STORED,
    location_b INT GENERATED ALWAYS AS (GREATEST(pickup_id, drop_id)) STORED,
    passengers SMALLINT NOT NULL CHECK (passengers > 0),
    distance_km DECIMAL(7,2) NOT NULL CHECK (distance_km > 0),
    base_fare DECIMAL(10,2) NOT NULL CHECK (base_fare >= 0),
    price_per_km DECIMAL(10,2) NOT NULL CHECK (price_per_km >= 0),
    extras_total DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (extras_total >= 0),
    total_fare DECIMAL(16,2) GENERATED ALWAYS AS
        (base_fare + ROUND(distance_km * price_per_km, 2) + extras_total) STORED,
    payment_method ENUM('CASH', 'UPI_DEMO') NOT NULL,
    status ENUM('CONFIRMED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'CONFIRMED',
    booking_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- Unique indexes permit multiple NULLs for released vehicles and drivers.
    held_cab BIGINT GENERATED ALWAYS AS
        (CASE WHEN status = 'CONFIRMED' THEN cab_id END) STORED,
    held_driver BIGINT GENERATED ALWAYS AS
        (CASE WHEN status = 'CONFIRMED' THEN driver_id END) STORED,
    UNIQUE (held_cab),
    UNIQUE (held_driver),
    INDEX customer_history (customer_id, booking_time),
    FOREIGN KEY (customer_id) REFERENCES users (user_id),
    FOREIGN KEY (cab_id) REFERENCES cabs (cab_id),
    FOREIGN KEY (driver_id) REFERENCES drivers (driver_id),
    FOREIGN KEY (location_a, location_b) REFERENCES routes (location_a, location_b)
) ENGINE=InnoDB;

CREATE TABLE booking_extras (
    booking_id BIGINT NOT NULL,
    service_id INT NOT NULL,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    PRIMARY KEY (booking_id, service_id),
    FOREIGN KEY (booking_id) REFERENCES bookings (booking_id),
    FOREIGN KEY (service_id) REFERENCES extra_services (service_id)
) ENGINE=InnoDB;
