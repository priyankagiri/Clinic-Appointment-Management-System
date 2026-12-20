# Setup Instructions

## Requirements

Install JDK 17 or newer and make `java` and `javac` available on `PATH`.

## Compile and run

Run these commands from the repository root in PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)
java -cp out com.airtribe.meditrack.Main
```

The console menu starts with two sample doctors. Register a patient, then use the displayed patient and doctor IDs to book an appointment. Enter appointment times as `yyyy-MM-dd HH:mm`; appointments must be in the future.

## Run manual tests

```powershell
javac -d out (Get-ChildItem -Recurse src/main/java,src/test/java -Filter *.java | ForEach-Object FullName)
java -cp out com.airtribe.meditrack.TestRunner
```

The test runner prints `All MediTrack manual tests passed.` when all checks succeed.
