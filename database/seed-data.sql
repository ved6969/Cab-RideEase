-- One-time sample catalog for empty tables. Distances are illustrative.
-- Vehicle and driver identifiers are fictional. There are no login accounts.
START TRANSACTION;

INSERT INTO cab_types (type_id, type_name, capacity, base_fare, price_per_km) VALUES
    (1, 'Mini', 4, 40.00, 10.00),
    (2, 'Sedan', 4, 60.00, 14.00),
    (3, 'SUV', 6, 90.00, 18.00),
    (4, 'Luxury', 4, 150.00, 25.00);

INSERT INTO cabs (type_id, vehicle_number, model) VALUES
    (1, 'DEMO-001', 'Swift'),
    (2, 'DEMO-002', 'City'),
    (3, 'DEMO-003', 'Scorpio'),
    (4, 'DEMO-004', 'E-Class');

INSERT INTO drivers (name, phone, license_number) VALUES
    ('Demo Driver A', '0000000001', 'DEMO-DL-01'),
    ('Demo Driver B', '0000000002', 'DEMO-DL-02'),
    ('Demo Driver C', '0000000003', 'DEMO-DL-03'),
    ('Demo Driver D', '0000000004', 'DEMO-DL-04');

INSERT INTO extra_services (service_name, price) VALUES
    ('Extra luggage', 50.00),
    ('Child seat', 75.00);

INSERT INTO locations (location_id, location_name) VALUES
    (1, 'Katraj'),
    (2, 'Swargate'),
    (3, 'Pune Station'),
    (4, 'Hinjewadi'),
    (5, 'Wakad'),
    (6, 'Kothrud'),
    (7, 'Hadapsar'),
    (8, 'Viman Nagar'),
    (9, 'Shivajinagar'),
    (10, 'Baner');

INSERT INTO routes (location_a, location_b, distance_km) VALUES
    (1, 2, 8.00),
    (1, 3, 12.00),
    (1, 4, 20.00),
    (1, 5, 15.00),
    (1, 6, 11.00),
    (1, 7, 14.00),
    (1, 8, 20.00),
    (1, 9, 11.00),
    (1, 10, 16.00),
    (2, 3, 5.00),
    (2, 4, 21.00),
    (2, 5, 17.00),
    (2, 6, 7.00),
    (2, 7, 10.00),
    (2, 8, 13.00),
    (2, 9, 5.00),
    (2, 10, 12.00),
    (3, 4, 22.00),
    (3, 5, 19.00),
    (3, 6, 10.00),
    (3, 7, 9.00),
    (3, 8, 8.00),
    (3, 9, 5.00),
    (3, 10, 14.00),
    (4, 5, 6.00),
    (4, 6, 18.00),
    (4, 7, 30.00),
    (4, 8, 28.00),
    (4, 9, 18.00),
    (4, 10, 10.00),
    (5, 6, 14.00),
    (5, 7, 26.00),
    (5, 8, 23.00),
    (5, 9, 14.00),
    (5, 10, 6.00),
    (6, 7, 16.00),
    (6, 8, 18.00),
    (6, 9, 7.00),
    (6, 10, 10.00),
    (7, 8, 14.00),
    (7, 9, 13.00),
    (7, 10, 22.00),
    (8, 9, 12.00),
    (8, 10, 20.00),
    (9, 10, 9.00);

COMMIT;
