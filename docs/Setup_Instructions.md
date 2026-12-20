# Setup Instructions

## Requirements

Install JDK 17 or newer and ensure `java`, `javac`, and `javadoc` are available on `PATH`. Verify the installation in PowerShell:

```powershell
java -version
javac -version
javadoc --version
```

## Compile and launch

From the repository root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -Xlint:all -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)
java "-Dfile.encoding=UTF-8" -cp out com.airtribe.meditrack.Main
```

The application starts with two sample doctors. Use the menu to add doctors and patients, schedule and confirm visits, and create bills. Selecting **Save and exit** persists data as CSV files under `data/`.

To load saved data:

```powershell
java "-Dfile.encoding=UTF-8" -cp out com.airtribe.meditrack.Main --loadData
```

To use a different data directory:

```powershell
java "-Dmeditrack.data.dir=$env:TEMP\meditrack-data" "-Dfile.encoding=UTF-8" -cp out com.airtribe.meditrack.Main --loadData
```

## Run manual tests

```powershell
javac -Xlint:all -d out (Get-ChildItem -Recurse src/main/java,src/test/java -Filter *.java | ForEach-Object FullName)
java -cp out com.airtribe.meditrack.TestRunner
```

Expected output: `All MediTrack manual tests passed.`

## Generate JavaDoc

```powershell
javadoc -quiet -Xdoclint:none -d docs/apidocs -sourcepath src/main/java -subpackages com.airtribe.meditrack
```

Open `docs/apidocs/index.html` to browse the generated APIs.

## Browser dashboard

Open [index.html](../index.html) directly in a modern browser. This dashboard is a standalone demo; browser local storage is separate from the Java app's CSV data.

The browser dashboard saves changes automatically:

- Adding a doctor, patient, or appointment uses `localStorage`.
- Cancelled appointments are also saved automatically.
- Data remains in the same browser until browser storage is cleared.
- Browser data is not written to the Java application's `data/*.csv` files.

![MediTrack browser dashboard](./images/meditrack-dashboard.png)

## Java data saving

In the Java console application:

- Choose menu option `16` to save the current clinic data immediately.
- Choose menu option `0` to exit and save automatically.

The Java application writes data to:

- `data/doctors.csv`
- `data/patients.csv`
- `data/appointments.csv`

To load the saved CSV data on the next launch:

```powershell
java "-Dfile.encoding=UTF-8" -cp out com.airtribe.meditrack.Main --loadData
```

The Java console and browser dashboard store data separately. Doctor, patient, or appointment changes made in one interface are not automatically transferred to the other.

## Useful source locations

- Entry point: `src/main/java/com/airtribe/meditrack/Main.java`
- Data files: `data/doctors.csv`, `data/patients.csv`, and `data/appointments.csv`
- Manual tests: `src/test/java/com/airtribe/meditrack/TestRunner.java`
