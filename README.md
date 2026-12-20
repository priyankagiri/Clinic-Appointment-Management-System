# MediTrack - Clinic & Appointment Management System

A small Core Java 17 console application for managing doctors, patients, appointments, and consultation bills. Data is held in memory and is reset when the application exits.

## Browser dashboard

Open [index.html](./index.html) in a browser for a standalone, responsive MediTrack dashboard. The demo supports searching, registering patients, booking and cancelling appointments, and viewing consultation bills. Browser demo data is saved in local storage and is separate from the Java console application's in-memory data.

## Requirements

- JDK 17 or newer
- PowerShell (commands below use Windows paths)

## Build and run

From the repository root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)
java -cp out com.airtribe.meditrack.Main
```

The application starts with two sample doctors. Register a patient before booking an appointment. Appointment times use `yyyy-MM-dd HH:mm` and must be in the future. A doctor cannot be booked twice for the same time.

## Manual tests

```powershell
javac -d out (Get-ChildItem -Recurse src/main/java,src/test/java -Filter *.java | ForEach-Object FullName)
java -cp out com.airtribe.meditrack.TestRunner
```

Expected output:

```text
All MediTrack manual tests passed.
```

## Project layout

- `entity/` - clinic domain objects
- `service/` - doctor, patient, and appointment operations
- `contracts/` - shared behavior contracts (`interface` is a reserved Java keyword)
- `util/` - validation, date formatting, and ID generation
- `exception/` - domain errors
- `src/test/` - dependency-free manual test runner

### Example flow

1. Select **2** to register a patient and note their generated ID.
2. Select **1** to view the seeded doctors and their IDs.
3. Select **3** to book an appointment.
4. Select **4** to review appointments, **5** to cancel, or **6** to generate a bill.
