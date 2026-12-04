# Vehicle Rental Management System (Java OOP CW1)

A standalone desktop Java Swing application built with Object-Oriented Programming principles for managing vehicle fleets, customers, rental bookings, returns, and billing receipts.

## Project Structure

- `Main.java` — Application entry point (initializes persistence, sample seed data, and Swing UI)
- `src/com/vehiclerental/model/`
  - `Billable.java` — Interface defining polymorphic rental cost calculation
  - `Vehicle.java` — Abstract base class encapsulating shared vehicle attributes and validation
  - `Car.java`, `Van.java`, `Motorbike.java` — Subclasses overriding `calculateRentalCost(int days)` and `getTypeSpecificDetails()`
  - `Customer.java`, `Rental.java`, `Payment.java` — Domain entities and billing/receipt logic
  - `VehicleStatus.java`, `RentalStatus.java`, `FuelType.java`, `PaymentMethod.java` — Domain enums
- `src/com/vehiclerental/exception/` — Custom exception hierarchy (`RentalException`, `ValidationException`, `VehicleUnavailableException`, `EntityNotFoundException`, `DuplicateEntityException`)
- `src/com/vehiclerental/persistence/` — `DataRepository` interface and `FileDataRepository` (saves to `data/rental_system.dat`)
- `src/com/vehiclerental/service/` — `RentalService` (CRUD, search/filtering, business rules, dashboard metrics)
- `src/com/vehiclerental/ui/` — Swing GUI (`MainFrame`, `DashboardPanel`, `VehiclesPanel`, `CustomersPanel`, `RentalsPanel`, modal dialogs, and `UiTheme`)
- `test/com/vehiclerental/RentalSystemTest.java` — Automated verification suite

## How to Compile and Run (PowerShell)

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = @(Get-ChildItem -Recurse -Path src, test -Filter *.java | ForEach-Object { $_.FullName }) + @((Resolve-Path Main.java).Path)
javac -d out $files
java -cp out Main
```

## How to Run Automated Tests

```powershell
java -cp out com.vehiclerental.RentalSystemTest
```
