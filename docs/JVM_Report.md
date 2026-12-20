# JVM Report

MediTrack targets Java 17 and runs on the Java Virtual Machine (JVM). The JDK includes the compiler and developer tools; the JRE conceptually contains the JVM and runtime libraries. Modern JDK distributions package the runtime with the JDK.

## Class loader subsystem

The JVM loads bytecode on demand. The bootstrap loader loads core Java classes, the platform loader loads platform modules, and the application class loader loads MediTrack and other application classes. After loading, the JVM links classes (verification, preparation, and resolution) and initializes static fields and static initializer blocks before first active use.

## Runtime data areas

- **Heap:** shared area for objects such as patients, doctors, appointments, and their data stores. Garbage collection reclaims unreachable objects.
- **Java stacks:** each thread has frames for method calls, local variables, and intermediate calculations. A frame is pushed on invocation and removed when the call returns.
- **Method area:** shared runtime representation of class metadata, method bytecode, and runtime constant pools. HotSpot commonly stores class metadata in native Metaspace.
- **PC register:** each JVM thread tracks the address of the current bytecode instruction; native methods have no ordinary Java bytecode PC.
- **Native method stacks:** support native code invoked through the Java Native Interface.

## Execution engine

The interpreter executes bytecode instructions. The JIT compiler identifies frequently executed (“hot”) code and compiles it to native machine code for faster repeated execution. Runtime profiling and garbage collection are also coordinated by the JVM.

## JIT compiler vs. interpreter

Interpretation has low startup overhead and is useful for code executed infrequently. JIT compilation spends time compiling hot methods but can improve throughput for repeated work. The JVM can use both approaches during one process; this is not a source-level choice made by MediTrack.

## Write Once, Run Anywhere

`javac` compiles Java source into platform-independent `.class` bytecode. A compatible JVM on each operating system executes that bytecode, which provides portability while still depending on the JVM version and any platform-specific integrations.

## MediTrack runtime walkthrough

`Main` starts the application, creates service and entity objects on the heap, and uses collection-backed stores for records. Appointment booking is synchronized to protect the doctor's time-slot check and insertion; the ID generator uses `AtomicInteger` for thread-safe sequence updates. Java streams process searches, sorted appointment lists, averages, and appointment-count analytics.

## Verify and launch

From the repository root in PowerShell:

```powershell
javac -Xlint:all -d out (Get-ChildItem -Recurse src/main/java,src/test/java -Filter *.java | ForEach-Object FullName)
java -cp out com.airtribe.meditrack.TestRunner
java "-Dfile.encoding=UTF-8" -cp out com.airtribe.meditrack.Main
```

The dependency-free manual runner prints `All MediTrack manual tests passed.` after successful checks.
