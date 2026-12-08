# Advanced Java Collections & Functional Programming Management System

A real-time Java application demonstrating **Java Advanced Collections Framework** and **Java 8+ Functional Programming** concepts through practical implementations in Student and Employee Management.

---

## 1. Project Overview

The **Advanced Collections & Functional Programming Management System** demonstrates the internal mechanics of Java data structures, concurrency handling, iterator behavior, memory management with garbage collection, lambda expressions, the Stream API, Collectors, method references, and parallel streams.

The project features a console-based, interactive menu connecting 8 distinct architectural modules.

---

## 2. Technology Requirements

- **Java Development Kit (JDK)**: Java 17 or higher (Verified with OpenJDK 21 LTS)
- **Build Tool**: Apache Maven 3.6+
- **IDE**: Visual Studio Code (or any modern Java IDE: IntelliJ IDEA, Eclipse)
- **Core Topics**: Java Collections Framework, Multi-threading & Concurrency, Memory References, Lambda Expressions, Stream API, OOP Principles

---

## 3. Apache Maven Installation & Verification Guide

### Step 1: Verify Java and Maven
Open Windows PowerShell and check:
```powershell
java -version
javac -version
mvn -version
```

### Step 2: If Maven is Not Installed (`mvn` not recognized)
Follow these exact steps:
1. **Download Maven Binary ZIP**:
   - Visit: [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi)
   - Download the file: `apache-maven-3.9.x-bin.zip`
2. **Extract the ZIP**:
   - Extract the downloaded archive to a directory, e.g., `C:\Program Files\Apache\apache-maven-3.9.6` or `C:\apache-maven-3.9.6`.
3. **Configure Environment Variables (`MAVEN_HOME`)**:
   - Press `Win + S`, type **Environment Variables**, and select **Edit the system environment variables**.
   - Click **Environment Variables...**
   - Under **User variables** (or System variables), click **New...**:
     - Variable name: `MAVEN_HOME`
     - Variable value: `C:\Program Files\Apache\apache-maven-3.9.6`
4. **Update `PATH`**:
   - Locate the `Path` variable under User/System variables and select **Edit...**.
   - Click **New** and add: `%MAVEN_HOME%\bin` (or `C:\Program Files\Apache\apache-maven-3.9.6\bin`).
   - Click **OK** on all dialogs.
5. **Restart VS Code / PowerShell**:
   - Close and reopen VS Code to reload your updated environment variables.
   - Run `mvn -version` to confirm successful installation.

---

## 4. Project Folder Structure

```
Advanced-Java-Collections/
│
├── pom.xml                                       <- Maven Configuration
│
└── src/
    └── main/
        └── java/
            └── com/
                └── advancedjava/
                    │
                    ├── Main.java                 <- Interactive Console Menu & Suite Runner
                    │
                    ├── hashmap/
                    │   └── HashMapDemo.java      <- Module 1: Internals, Buckets, Collisions, Treeification
                    │
                    ├── concurrent/
                    │   └── ConcurrentHashMapDemo.java <- Module 2: Concurrency, CAS, Node Locking, Attendance
                    │
                    ├── iterator/
                    │   └── IteratorDemo.java     <- Module 3: Fail-Fast, modCount, Weakly Consistent & Snapshot
                    │
                    ├── weakmap/
                    │   └── WeakHashMapDemo.java  <- Module 4: WeakReferences, GC Behavior, Session Cache
                    │
                    ├── functional/
                    │   └── LambdaDemo.java       <- Module 5: Functional Interfaces, Predicate, Function, etc.
                    │
                    ├── streams/
                    │   └── StreamAPIDemo.java    <- Module 6: Streams, Collectors, Performance Analytics
                    │
                    ├── methodreference/
                    │   └── MethodReferenceDemo.java <- Module 7: 4 Types of Method References
                    │
                    ├── parallel/
                    │   └── ParallelStreamDemo.java <- Module 8: ForkJoinPool, Multi-core Benchmarks, Tax Math
                    │
                    ├── model/
                    │   ├── Student.java          <- Student Domain Model
                    │   └── Employee.java         <- Employee Domain Model
                    │
                    └── service/
                        ├── StudentService.java   <- Student Operations & Preloaded Datasets
                        └── EmployeeService.java  <- Employee Operations & Preloaded Datasets
```

---

## 5. Architectural Module Deep Dives

### Module 1: HashMap Internal Working (`HashMapDemo.java`)
- **Key-Value Storage**: Demonstrates `put()`, `get()`, `remove()`, and `containsKey()`.
- **Hashing Mechanism**:
  1. `int h = key.hashCode();`
  2. High-order bit spreading: `hash = h ^ (h >>> 16);` (mixes top 16 bits to reduce collision in power-of-2 tables).
  3. Bucket Index: `index = (capacity - 1) & hash;` (replaces slow modulo operator `%`).
- **`hashCode()` and `equals()` Contract**: Demonstrates why both must be overridden consistently to guarantee key lookup and equality.
- **Collision Handling**: Deliberately creates colliding keys (`EMP_COLLIDE_1`, `EMP_COLLIDE_2`) to show how entries chain into bucket linked lists (`Node<K,V>`).
- **Treeification Concept**: Details `TREEIFY_THRESHOLD = 8`, `UNTREEIFY_THRESHOLD = 6`, and `MIN_TREEIFY_CAPACITY = 64` where lists convert to Red-Black Trees (`TreeNode<K,V>`) for $O(\log n)$ performance.
- **Resizing & Load Factor**: Explains default capacity (16), load factor ($0.75$), and rehashing when threshold (12 entries) is exceeded.
- **Practical Feature**: Employee directory lookup and bucket distribution inspection.

### Module 2: ConcurrentHashMap (`ConcurrentHashMapDemo.java`)
- **Atomic Operations**: `putIfAbsent()`, `replace(k, oldVal, newVal)`, `computeIfAbsent()`, and conditional `remove()`.
- **Race Condition Benchmark**: 10 threads concurrently executing 500 insertions each. Proves data loss in standard `HashMap` vs exact count in `ConcurrentHashMap`.
- **Real-Time Attendance Kiosks**: 5 automated kiosk threads simultaneously logging employee scans using thread-safe `computeIfAbsent` and `AtomicInteger`.
- **Internal Locking Architecture**: Explains Java 8+ elimination of Segment locks in favor of CAS (Compare-And-Swap) for empty buckets and node-level synchronized blocks on occupied bucket head nodes. Reads (`get()`) remain completely lock-free.

### Module 3: Fail-Fast vs Fail-Safe Iterators (`IteratorDemo.java`)
- **Fail-Fast Mechanics**: How `modCount` vs `expectedModCount` triggers `ConcurrentModificationException` during structural list changes.
- **Safe Element Removal**: Using `Iterator.remove()` to keep `modCount` and `expectedModCount` in sync.
- **Bidirectional Traversal**: Using `ListIterator` to navigate forward/backward and perform in-place `set()` modifications.
- **Weakly Consistent Iterator**: Using `ConcurrentHashMap` to mutate entries during iteration without exceptions.
- **Snapshot Iterator**: Using `CopyOnWriteArrayList` where mutations create a new backing array, allowing the iterator's snapshot to remain immutable.
- **Terminology Clarification**: Explains that "Fail-Safe" is an informal industry colloquialism; the official Java specifications designate these as *Weakly Consistent* and *Snapshot* iterators.
- **Practical Feature**: Academic probation audit filtering failing students safely.

### Module 4: WeakHashMap (`WeakHashMapDemo.java`)
- **Weak References**: Contrast between strong references (`Object obj = new Object()`) and `java.lang.ref.WeakReference`.
- **Automatic Garbage Collection**: How unreferenced keys are reclaimed by JVM GC and cleared from the `WeakHashMap`.
- **Memory Retention Comparison**: Shows standard `HashMap` retaining discarded keys (memory leak risk) vs `WeakHashMap` reclaiming them.
- **Temporary User Session Cache**: Session tokens that automatically expire and clear when external references are set to `null`.
- **GC Non-Determinism**: Explicit explanation that `System.gc()` is a non-deterministic hint, and why `WeakHashMap` is suited for caches rather than critical business state.

### Module 5: Lambda Expressions & Functional Interfaces (`LambdaDemo.java`)
- **Syntax & Execution**: `(parameters) -> expression` vs Anonymous Inner Classes (bytecode `invokedynamic` vs separate `.class` file, lexical `this` scoping).
- **Core Standard Interfaces**:
  - `Predicate<T>`: `boolean test(T t)`
  - `Function<T, R>`: `R apply(T t)`
  - `Consumer<T>`: `void accept(T t)`
  - `Supplier<T>`: `T get()`
- **Custom Functional Interface**: `@FunctionalInterface PerformanceEvaluator<T>`.
- **Practical Feature**: Multi-criteria employee salary filtering and student eligibility checking with chained predicates (`and()`, `or()`, `negate()`).

### Module 6: Stream API & Collectors (`StreamAPIDemo.java`)
- **Creation**: From collections, `Stream.of()`, and `Arrays.stream()`.
- **Intermediate Pipeline**: `filter()`, `map()`, `sorted()`, `distinct()`, `limit()`, `skip()`.
- **Terminal Operations**: `reduce()` for custom aggregations, `forEach()`, and `collect()`.
- **Advanced Collectors**:
  - `Collectors.toList()`, `Collectors.toSet()`
  - `Collectors.groupingBy()`: Group students by department
  - `Collectors.partitioningBy()`: Separate passing and failing students
  - `Collectors.counting()`: Count department enrollments
  - `Collectors.averagingDouble()`: Calculate average department scores
  - `Collectors.summingDouble()`: Calculate total payroll and marks
- **Practical Feature**: Executive University Performance Dashboard with rankings, department breakdowns, and intervention alerts.

### Module 7: Method References (`MethodReferenceDemo.java`)
- **Side-by-Side Comparison** with Lambdas across all 4 types:
  1. **Static Method Reference**: `Employee::isHighEarner`
  2. **Instance Method of a Particular Object**: `formatter::printStudentBanner`
  3. **Instance Method of an Arbitrary Object of a Type**: `Student::getName`, `String::toUpperCase`
  4. **Constructor Reference**: `Student::new`, `ArrayList::new`
- **Practical Feature**: Applied stream pipelines for student badge generation and bonus eligibility evaluation.

### Module 8: Parallel Streams (`ParallelStreamDemo.java`)
- **ForkJoinPool Architecture**: Common pool inspection (`getParallelism()`, CPU cores - 1).
- **Thread Identification**: Verifying work distribution across `ForkJoinPool.commonPool-worker-X` threads.
- **Performance Benchmarks**:
  - *Small Dataset (12 items)*: Shows sequential stream outperforming parallel due to thread splitting/scheduling overhead.
  - *Large Dataset (500,000 items)*: Shows parallel stream achieving massive multi-core speedup (2.5x - 3.5x faster) on progressive tax calculations.
- **Architectural Rules**: Doug Lea's $N \times Q > 10,000$ rule, Spliterator efficiency (ArrayList vs LinkedList), and ForkJoinPool blocking hazards.

---

## 6. How to Build & Run

### Method A: Using Apache Maven (Recommended)

1. **Compile the Project**:
   ```powershell
   mvn clean compile
   ```

2. **Run the Interactive Console Application**:
   ```powershell
   mvn exec:java -Dexec.mainClass="com.advancedjava.Main"
   ```

3. **Build the Standalone JAR**:
   ```powershell
   mvn clean package
   java -jar target/Advanced-Java-Collections-1.0.0.jar
   ```

---

### Method B: Using Standard Java JDK (Without Maven)

If Maven is not yet configured on your machine, you can run the project directly using the installed Java 21 JDK:

1. **Compile all Java source files**:
   ```powershell
   New-Item -ItemType Directory -Force -Path target/classes
   $files = Get-ChildItem -Path src/main/java -Filter *.java -Recurse | Select-Object -ExpandProperty FullName
   javac -d target/classes -encoding UTF-8 $files
   ```

2. **Run the Interactive Application**:
   ```powershell
   java -cp target/classes com.advancedjava.Main
   ```

3. **Run the Complete Test Suite Non-interactively**:
   ```powershell
   java -cp target/classes com.advancedjava.Main --all
   ```

---

## 7. Interactive Menu Options

When launched, the application displays:

```
==================================================
 ADVANCED JAVA COLLECTIONS & FUNCTIONAL PROGRAMMING
==================================================

1. HashMap Internal Working
2. ConcurrentHashMap Demonstration
3. Fail-Fast vs Fail-Safe Iterators
4. WeakHashMap Demonstration
5. Lambda Expressions & Functional Interfaces
6. Stream API & Collectors
7. Method References
8. Parallel Streams
9. Run Complete Demonstration
10. Exit

Enter Your Choice:
```

- Options `1` through `8` run individual, focused deep-dive demonstrations.
- Option `9` runs all 8 modules sequentially with complete benchmarks.
- Option `10` exits the application gracefully.

---

## 8. Sample Dataset Summary

### Students (12 Preloaded Records)
- Spans 5 Departments: *Computer Science, Information Technology, Electronics, Mechanical, Civil*
- Marks range from $43.5$ (Fail) to $95.0$ (Grade A+ distinction)
- Includes pass/fail status and honors indicators

### Employees (12 Preloaded Records)
- Spans 5 Departments: *Software Engineering, Data Science, Human Resources, Finance, DevOps*
- Salaries range from $\$68,000.00$ to $\$175,000.00$
- Attendance tracking with statuses: *Present, Absent, On Leave*
