# MediTrack - Clinic & Appointment Management System

MediTrack is a Java 17 console application for maintaining clinic doctors, patients, appointments, and consultation bills. It demonstrates OOP, collections, generics, enums, cloning, CSV persistence, serialization, exceptions, concurrency basics, and Java streams.

The optional browser dashboard is available at [index.html](./index.html). It is a standalone demo; its browser local storage is separate from the Java application's CSV files.

## Requirements

- JDK 17 or newer (`java`, `javac`, and `javadoc` on `PATH`)
- PowerShell for the commands below

See [Setup_Instructions.md](./docs/Setup_Instructions.md) and [JVM_Report.md](./docs/JVM_Report.md).

## Build and run

Run from the repository root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -Xlint:all -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)
java "-Dfile.encoding=UTF-8" -cp out com.airtribe.meditrack.Main
```

The console starts with two sample doctors. Selecting **Save and exit** writes `doctors.csv`, `patients.csv`, and `appointments.csv` under `data/`. The directory is created automatically and is ignored by Git.

To load the CSV files on startup:

```powershell
java "-Dfile.encoding=UTF-8" -cp out com.airtribe.meditrack.Main --loadData
```

Override the data directory when needed:

```powershell
java "-Dmeditrack.data.dir=$env:TEMP\meditrack-data" "-Dfile.encoding=UTF-8" -cp out com.airtribe.meditrack.Main --loadData
```

Appointment date/time input uses `yyyy-MM-dd HH:mm` and must be in the future. New appointments start as `PENDING`; confirm them before the visit. The standard bill adds the configured 5% tax. Follow-up bills use a 50% consultation-fee discount before tax. Fees are displayed in INR.

## Console menu

The menu supports doctor and patient listing, creation, updates and removal; patient searches by ID/name/age; booking, confirming, listing and cancelling appointments; standard/follow-up billing; clinic analytics; and manual save. Removing a doctor or patient with an active appointment is blocked.

### Example output

```text
MediTrack Clinic & Appointment Management
1. List doctors
2. Add doctor
...
Added doctor: DOC-3
Registered patient ID: PAT-4
Booked appointment ID: APT-5 (PENDING)
Appointment confirmed.
Bill BILL-6 | Patient: Jamie Rao | Subtotal: ₹800.00 | Tax: ₹40.00 | Total: ₹840.00
Clinic data saved. Goodbye.
```

IDs in the example are illustrative; actual sequence values depend on existing data.

## Manual tests

```powershell
javac -Xlint:all -d out (Get-ChildItem -Recurse src/main/java,src/test/java -Filter *.java | ForEach-Object FullName)
java -cp out com.airtribe.meditrack.TestRunner
```

Expected output:

```text
All MediTrack manual tests passed.
```

## JavaDoc

Generate API documentation locally:

```powershell
javadoc -quiet -Xdoclint:none -d docs/apidocs -sourcepath src/main/java -subpackages com.airtribe.meditrack
```

Generated API documentation is available at [docs/apidocs/index.html](./docs/apidocs/index.html).

## Project layout

- `entity/` - medical entities, doctors, patients, appointments, statuses, and bills
- `service/` - CRUD, search, appointment scheduling, and analytics
- `util/` - CSV/serialization I/O, generic storage, validation, dates, and IDs
- `constants/` - tax and data-file configuration
- `contracts/` - `Searchable` and `Payable` (`interface` is a reserved Java keyword)
- `exception/` - domain errors
- `src/test/` - dependency-free manual test runner
- `docs/` - setup, JVM, and design notes
