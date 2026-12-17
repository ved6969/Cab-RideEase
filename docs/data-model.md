# RideEase data model

The catalog describes what can be booked today. Each booking keeps the
distance, rates and selected service prices that the customer confirmed.
Editing the catalog must never change the amount on a previous receipt.

## Relationships

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : places
    CAB_TYPES ||--o{ CABS : classifies
    CABS ||--o{ BOOKINGS : serves
    DRIVERS ||--o{ BOOKINGS : drives
    LOCATIONS ||--o{ ROUTES : "lower endpoint ID"
    LOCATIONS ||--o{ ROUTES : "higher endpoint ID"
    ROUTES ||--o{ BOOKINGS : prices
    BOOKINGS ||--o{ BOOKING_EXTRAS : includes
    EXTRA_SERVICES ||--o{ BOOKING_EXTRAS : identifies
```

- **Accounts.** Customers can access their own bookings. Admins manage the
  catalog and bookings. The service layer checks the authenticated role and
  ownership. Sample data contains no accounts or passwords.
- **Fleet.** A cab type describes a category and its rates. A cab is an
  individual registered vehicle. Drivers and vehicles are assigned per ride.
  Disabling one prevents future assignments without removing ride history.
- **Routes.** Store the smaller location ID first. A trip from Wakad (5) to
  Katraj (1) uses the same distance as the reverse trip, with pickup 5 and
  drop 1 recorded separately. Reject equal endpoints and missing routes.
- **Booking lifecycle.** A confirmed ride holds one driver and one vehicle.
  Completion or cancellation releases both. These are final states. Only
  completed rides contribute to revenue.

## Sample fare checks

All distances are illustrative. The ten locations have 45 unordered pairs.
The values below use the 15 km Katraj to Wakad example, without paid extras.

| Category | Seats | Base (INR) | INR/km | Total (INR) | Included services |
| --- | ---: | ---: | ---: | ---: | --- |
| Mini | 4 | 40 | 10 | 190 | AC |
| Sedan | 4 | 60 | 14 | 270 | AC, water |
| SUV | 6 | 90 | 18 | 360 | AC, water, extra space |
| Luxury | 4 | 150 | 25 | 525 | AC, water, Wi-Fi, premium seating |

A Sedan with extra luggage costs INR 320. Adding a child seat brings the
total to INR 395. With five passengers only the SUV is eligible. These
checks assume there is a free vehicle and driver.

## Offline MySQL design

The [schema](../database/schema.sql) uses the unique endpoint pair as the
booking's route reference. The database derives both endpoints from the
pickup and drop IDs, so a separate booking route ID cannot disagree with
the direction entered by the customer. Unique held-driver and held-cab
indexes block two confirmed bookings from using the same resource.
When a booking ends, its held identifiers become NULL.

For a future booking transaction, check the customer's role, availability,
capacity and current prices before committing. Save the fare snapshot and
extra rows together. The service must ensure that the extra prices sum to
`extras_total` and that terminal bookings cannot be reopened. Round the
distance charge to two decimal places using `RoundingMode.HALF_UP`.

The [sample catalog](../database/seed-data.sql) is for design review.
The running code uses local files and does not execute the SQL scripts.

## Phase 3 Java model

- [User](../src/main/java/com/rideease/model/User.java) provides shared
  profile validation for Customer and Admin. Their role is fixed by the
  subclass. AuthService checks the session, role and booking ownership.
- [Cab](../src/main/java/com/rideease/model/Cab.java) describes a category.
  Mini, Sedan, SUV and Luxury override the included services. Their default
  constructors use the sample catalog above. Constructors accepting a
  capacity and a Tariff allow later catalog updates. Vehicle identifies a
  specific car in that category.
- [FareBreakdown](../src/main/java/com/rideease/model/FareBreakdown.java)
  keeps immutable route, tariff and extra values. Only the distance charge
  needs rounding. The booking never looks up a new price for a past trip.
- [Booking](../src/main/java/com/rideease/model/Booking.java) enforces seat
  limits, active assignment and final states for one ride. The file repository checks for overlapping assignments when saving.

## Phase 4 local files

The [repositories](../src/main/java/com/rideease/repository) accept a directory
for isolated tests or use the home folder described in the [README](../README.md).
No SQL scripts run at startup. A missing catalog uses the built-in sample
data. Missing profiles and bookings start as empty lists.

- Profile IDs and case-insensitive email addresses are unique. An update may
  change contact details but cannot change the role. Profile file v2 stores
  each user and their optional derived credentials together. Version 1 records
  stay passwordless and cannot authenticate. The next successful write upgrades
  the file without granting access to legacy profiles.
- The catalog is one immutable snapshot. Vehicles refer to categories by
  name and routes refer to locations by ID. A route is available in both
  directions. Saving a catalog replaces the entire current catalog.
- Bookings store their own customer, driver, vehicle, tariff, route and
  extras. Status updates load the stored booking and leave its details
  unchanged. Assignment checks run against confirmed bookings under the
  writer lock. Completing or cancelling a ride releases both resources.
- Each repository reads its whole file. A save takes a per-file lock,
  validates the old contents, encodes a new snapshot, flushes a temporary
  file and atomically replaces the old one. Saves fail if the filesystem
  cannot perform an atomic move. There is no transaction across files.
- Each file has a type and version header, explicit data fields and a CRC32
  checksum for accidental corruption. The format uses Java data streams
  with modified UTF-8 strings. Checksums do not provide access control.
  This design targets a small local desktop dataset.
