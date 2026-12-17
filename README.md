# RideEase

A Core Java desktop cab booking project. The Swing application, the admin
setup command and all tests run on JDK 25 without external dependencies.
No database server, SQL setup, internet connection or installer is required.

## Run on Windows

Open PowerShell in the CabBooking project root. Check the Java version and
launch the packaged application.

```powershell
java -version
java -jar .\out\RideEase.jar
```

1. Select **Create customer account**. Enter a name, email, ten-digit phone
   number and a passphrase of 15 to 128 characters. Sign in as **Customer**.
2. Choose a pickup, drop-off and passenger count. The list shows the lowest
   available fare first. Use **Swap** to reverse the route or **Refresh** to
   reload changes made in another window.
3. Select a category, review optional services and choose cash or simulated
   UPI. Confirm the ride to save it. **Save receipt** creates a new UTF-8
   text file. Pick an unused name so an existing file is never overwritten.
4. In **My rides**, enter a keyword and press Enter or Search, or filter by
   status. Select a row and open the receipt to cancel a confirmed booking.
   Open **My profile** to view your details. Use **Sign out** to switch roles.

### Open just the admin dashboard

```powershell
java -jar .\out\RideEase.jar --admin
```

This opens Overview directly and uses your existing local data. **Exit**
closes the window. It creates no account. Anyone able to run this command
under your Windows account can manage your local data until you configure
an administrator. Use it only on a trusted desktop.

Once an admin profile exists, the shortcut refuses to start. Run the normal
command without the flag and sign in as Admin instead. The normal launch
always shows the login screen.

### One-time administrator setup

On the trusted local Windows account, run the following in an interactive
PowerShell terminal. It prompts for a new name, email, phone and password.
There is no default password. Use a different email from customer accounts.

```powershell
java -cp .\out\RideEase.jar com.rideease.service.AdminSetup
```

The registration screen creates only customers. The command allows one
credentialed administrator per data folder. Sign in with **Admin** to manage
the fleet, locations, routes and rates. Select a vehicle or driver and use
**Edit selected** to change details or clear **Active**. Add a location
before entering its route distances. Use **Bookings** to open a ride receipt
and complete or cancel it. Reports count completed fares by booking date.

## Rebuild and verify

From the project root, use JDK 25 and the included PowerShell build script.

```powershell
javac -version
powershell -NoProfile -File .\build.ps1 -Package
```

The script compiles main and test code separately with all lint warnings
treated as errors. It runs the assertion-enabled test suites without a
display and packages the application only on success. Omit `-Package` to
run just the build and tests. Rendered test screens go under `out/previews`.
If local script policy blocks the script, you can instead build the JAR
directly in PowerShell. These fallback commands do not run the tests.

```powershell
$sources = (Get-ChildItem src/main/java -Recurse -File -Filter *.java).FullName
javac --release 25 -encoding UTF-8 -Xlint:all -Werror -d out/main @sources
if ($LASTEXITCODE -ne 0) { throw "Compilation failed" }
jar --create --file out/RideEase.jar --main-class com.rideease.Main -C out/main .
```

For a live Swing check after building with the script, use the command below.
It opens, exercises and closes a window using temporary data. Leave the test
window alone while it runs. This test is separate from the headless suites.

```powershell
java -ea -cp "out/RideEase.jar;out/test" com.rideease.service.DesktopSmoke
```

## Architecture

The [main entry point](src/main/java/com/rideease/Main.java) connects MVC
screens to controllers and services. Controllers schedule slow tasks using
SwingWorker. Services check the current session, roles, ownership and fares.
Repositories read and atomically replace local files. Swing views never
perform account or booking queries directly.

- [Models](src/main/java/com/rideease/model) include the abstract User and
  Cab hierarchies, vehicles, drivers, routes, tariff snapshots and bookings.
- [Services](src/main/java/com/rideease/service) cover registration, login,
  sessions, booking, fleet management, pricing and reports.
- [Swing views](src/main/java/com/rideease/view) and [controllers](src/main/java/com/rideease/controller)
  share reusable panels, Java2D vehicle art, navigation icons and themes.
- [Repositories](src/main/java/com/rideease/repository) use JDK data streams,
  checksums, file locks and atomic moves. See the [data model](docs/data-model.md)
  and [verification log](docs/progress.md).

## Data, security and limits

The default directory is `.rideease` under Java's user home, usually
`$HOME\.rideease` on Windows. Data is shared between launches under that
OS account. Files appear on first save. Close the application before
backing up the entire directory. Restore a known-good backup on corruption.

| File | Data |
| --- | --- |
| `profiles.dat` | Profiles, roles, random salts and password hashes |
| `catalog.dat` | Current vehicles, drivers, rates, locations, distances and extras |
| `bookings.dat` | Bookings with original trip and fare details |

Each account uses a fresh 16-byte salt and a 32-byte PBKDF2-HMAC-SHA256
hash with 600,000 iterations. See [OWASP password storage guidance](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)
and [NIST password length guidance](https://pages.nist.gov/800-63-4/sp800-63b.html).
Phase 4 profiles without credentials remain readable but cannot sign in.
There is no automatic password recovery or profile claiming.

This project is intended for a trusted local desktop. The data files are
not encrypted. Anyone with filesystem write access can tamper with them.
Checksums detect accidental damage. Each file is updated independently,
so use one running instance for edits. The design loads each dataset into
memory. The four vehicles and drivers are fictional, and all 45 distances
between the ten Pune locations are examples. There is no GPS dispatch,
real payment processing or cloud sync. The earlier MySQL scripts are
design references only.
