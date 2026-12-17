# RideEase verification log

The scaffold, offline schema design, domain model and file repositories were
completed in phases 1-4. Model and repository tests passed on JDK 25. The SQL
scripts were reviewed offline only. Local file storage supersedes that design.

Each entry below records checks actually performed. The build compiles main and
test sources separately with JDK 25 and treats warnings as errors.

**Phase 5 - authentication.** Compilation and all three test suites passed. Account upgrade, login failure, role guards and logout were exercised in temporary storage. No real credentials were created.

**Phase 6 - shared Swing controls.** Four suites passed. Headless rendering checked light and dark cards and the four included Java2D vehicle icons.

**Phase 7 - sign-in UI.** Fixed serial warnings in the login panel. Five suites passed. Inspected offscreen login and registration renders at 1040 x 700 and 900 x 650.

**Phase 8 - customer dashboard.** Six suites passed. Checked 1200 x 800 and 900 x 650 renders and found a narrow-layout scrollbar and low spinner contrast for correction in Phase 9.

**Phase 9 - review and confirmation.** Seven suites passed. Tested fare and capacity revalidation, repeat confirmations, simulated UPI and availability. Rechecked the narrow dark layout after correcting the passenger contrast and horizontal overflow.

**Phase 10 - history and receipts.** Eight suites passed. Verified customer isolation, cancellation, release of an assigned vehicle, logout protection and the receipt total. Native save dialogs were not exercised.

**Phase 11 - admin dashboard and fleet.** Nine suites passed. Admin permissions, vehicle and driver additions, edits, deactivation, duplicate registration prevention and ride completion were verified.

**Phase 12 - pricing, locations and analytics.** Ten suites passed. Checked fare updates, stale quote rejection, location additions, reverse route edits, duplicate routes, date ranges and exclusion of active and cancelled rides from revenue.

**Phase 13 - Swing refinement.** All eleven suites passed. Inspected compact admin, fare review and receipt previews. Noted missing JTable headers on non-displayable offscreen components for explicit installation in Phase 14.

**Phase 14 - packaged application.** Compiled with JDK 25.0.2 using all lint
checks and warnings as errors. All 11 assertion-enabled test suites passed.
Packaged out/RideEase.jar and inspected the manifest and contents. The entry
point is com.rideease.Main. Confirmed compiled production classes were present
and checked for accidentally included test classes, SQL and data files.
The admin preview and live Swing test both showed the column headings.

Ran DesktopSmoke with the packaged JAR on the classpath and a temporary user
home. It opened a real Swing window, registered and signed in a customer,
booked a Sedan with luggage (INR 320), opened a receipt, cancelled, booked a
Mini, switched to admin, completed that ride, checked revenue (INR 190),
changed the Mini base price and signed out. The test closed its own window.
Ran AdminSetup in an interactive terminal with another isolated home and
verified that it saved the test profile. No permanent admin login was created.

The live test drives the application's Swing components. It does not test
physical mouse or keyboard input on every screen. The native receipt save
dialog was not tested. The SQL design was not executed. Tests used local
files and simulated payments only.

**Direct admin launch.** Added `java -jar .\out\RideEase.jar --admin` for
trusted desktops without an existing administrator. Recompiled and repackaged.
All 11 headless suites passed, including rejection of direct mode after admin
setup. The live Swing test opened Overview and Pricing, exited without a login
screen or saved profile, and repeated the regular customer and admin workflow.
