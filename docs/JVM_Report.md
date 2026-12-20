# JVM Report

MediTrack is a plain Java console application and has no external runtime dependencies. It targets Java 17 and uses standard library features including collections, streams, records, exceptions, and concurrency primitives.

## Compile-time check

From the repository root in PowerShell:

```powershell
javac -Xlint:all -d out (Get-ChildItem -Recurse src/main/java,src/test/java -Filter *.java | ForEach-Object FullName)
```

The application entry point is `com.airtribe.meditrack.Main`. Launch it with:

```powershell
java -cp out com.airtribe.meditrack.Main
```

The `out` directory contains generated class files and is not source. The program stores working data in memory and exits when the user selects **0**.
