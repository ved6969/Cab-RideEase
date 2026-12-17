# RideEase contributor instructions

## Phase boundary

The user authorized all remaining development phases. Complete them in order.
After each phase compile and test, fix any failures, record actual results in
docs/progress.md and proceed automatically after verification. Keep the
approved architecture, JDK-only stack and documentation current. Ask only for
a genuine blocker, a major architectural decision or a potentially destructive
action. Do not change unrelated files or projects. No system-wide installs,
unrelated deletions, GitHub pushes or deployment without explicit approval.
Keep empty leaf directories with `.gitkeep` until real content arrives.

## Toolchain

- Use the existing JDK 25. Check `java -version` and `javac -version` before
  changing the build. Do not install or switch to another JDK.
- Use only the Java standard library, including Swing, AWT and Java2D.
  Do not install, download, vendor or reference external dependencies.
- Compile with `javac --release 25 -encoding UTF-8` and run with `java`.
  Keep compiled output under `out/`. No Maven, Gradle or external test
  framework is required.

## Product requirements

RideEase is a desktop cab booking application for customers and administrators.
Customers sign up, sign in, select distinct pickup and drop locations from a
fixed list, compare eligible rides, confirm or cancel bookings and view their
own receipts and history. Administrators manage vehicles, drivers, prices,
locations, distances and bookings, and review completed-ride revenue.

- Support Mini, Sedan, SUV and Luxury with distinct capacity, pricing and
  included services. Recommend the cheapest available option that fits the
  passenger count. Use predefined bidirectional distances in kilometres.
- Show the fare in INR as base fare plus distance times the per-kilometre
  rate plus selected extras. Use `BigDecimal` for money. Preserve the confirmed
  price breakdown when an administrator changes rates.
- Support cash and simulated UPI only. Never collect real payment credentials.
- Only confirmed bookings can be completed or cancelled. Release the assigned
  vehicle and driver when a ride ends. Prevent duplicate confirmations.

## Architecture and coding conventions

Use MVC with service and repository layers under `com.rideease`.

| Package | Responsibility |
| --- | --- |
| `model`, `enums` | Domain objects, value types, roles and booking states |
| `view` | Swing screens, reusable components and dialogs |
| `controller` | Translate UI events to service calls and present results |
| `service` | Authorization, validation, fare calculation and booking rules |
| `repository` | Storage interfaces and approved storage implementations |
| `exception` | Domain and persistence exceptions |
| `config`, `util` | Runtime configuration and small shared helpers |

- Keep domain and service code independent of Swing. Views must not access
  storage directly. Enforce role and booking ownership checks in services.
- Encapsulate state with private fields and validated operations. Use an
  abstract cab category with polymorphic services, and compose bookings from
  customer, vehicle, driver, route and fare details. Keep mutable pricing
  separate from category behaviour.
- Use PascalCase for types, lowerCamelCase for fields and methods, and
  UPPER_SNAKE_CASE for constants. Use four spaces and one public type per file.
- Use specific exceptions for invalid input, unavailable rides and storage
  failures. Preserve underlying causes. Show actionable messages in the UI
  without leaking credentials or stack traces. Never ignore failures.

## Swing design

- Use a consistent palette, system fonts, generous spacing, rounded vehicle
  cards and clear fare breakdowns. Use Java2D for custom visuals and preserve
  keyboard focus, readable contrast and accessible labels in both themes.
- Use layout managers and scroll panes for resizing, and `CardLayout` for
  navigation. Keep shared styling in reusable components.
- Create and update Swing components on the event dispatch thread. Use
  `SwingWorker` for blocking operations and Swing timers for short animations.
  Keep entered data available after errors.

## Local persistence

The user chose Core Java files for storage. Use the file repositories and
their directory overrides for tests. Do not add a JDBC driver, use MySQL
or run the historical design scripts. Keep runtime data outside the project.

Preserve old receipts, keep the file version and checksum checks, and use
atomic replacement under the writer lock. Never reset a file after a read
failure. Only report a successful booking after the save completes.
Keep secrets out of source control. Never store plaintext passwords.

## Verification and documentation

- Run the build and tests with `powershell -NoProfile -File .\build.ps1`.
  Use `-Package` for release verification and follow README.md for the separate
  live Swing check. Keep all build output in out/.
- Mirror production packages under `src/test/java`. Use JDK-only tests
  with explicit checks or `java -ea`.
  Cover route reversal, identical endpoints, capacity, fare totals, price
  changes, access control and valid booking transitions.
- When applicable, test restart persistence and failed saves. Check resizing,
  keyboard navigation, error recovery and theme contrast on both dashboards.
- Keep setup and verified run instructions in `README.md`. Record design
  decisions in `docs/` and clearly identify any checks that could not run.
