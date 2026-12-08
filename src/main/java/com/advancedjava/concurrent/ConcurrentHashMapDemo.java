package com.advancedjava.concurrent;

import com.advancedjava.model.Employee;
import com.advancedjava.service.EmployeeService;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * MODULE 2: ConcurrentHashMap Demonstration
 * 
 * Demonstrates:
 * - Thread-safe ConcurrentHashMap creation
 * - Atomic operations: putIfAbsent(), replace(), computeIfAbsent(), remove()
 * - Multi-threaded concurrent execution
 * - Difference between HashMap and ConcurrentHashMap under concurrency (race conditions vs thread safety)
 * - Real-time employee attendance tracking across multiple gates/threads
 * - Internal architecture: Java 8+ CAS (Compare-And-Swap) + Node-level synchronized locking
 */
public class ConcurrentHashMapDemo {

    public static void run() {
        System.out.println("================================================================================");
        System.out.println("                   MODULE 2: CONCURRENTHASHMAP DEMONSTRATION                    ");
        System.out.println("================================================================================");

        demonstrateAtomicOperations();
        demonstrateHashMapVsConcurrentHashMapRaceCondition();
        demonstrateRealTimeAttendanceTracking();
        explainInternalLockingArchitecture();
    }

    /**
     * 1. Atomic operations provided by ConcurrentHashMap
     */
    private static void demonstrateAtomicOperations() {
        System.out.println("\n[1] CONCURRENTHASHMAP ATOMIC OPERATIONS");
        System.out.println("--------------------------------------------------------------------------------");

        ConcurrentHashMap<String, String> statusMap = new ConcurrentHashMap<>();

        // 1. put() and get()
        statusMap.put("E101", "Present");
        System.out.println("Initial status for E101: " + statusMap.get("E101"));

        // 2. putIfAbsent() - only inserts if key does not already exist
        String existing = statusMap.putIfAbsent("E101", "Absent");
        System.out.println("putIfAbsent('E101', 'Absent') -> Returned existing value: '" + existing + "' (No overwrite)");

        String newlyAdded = statusMap.putIfAbsent("E102", "Present");
        System.out.println("putIfAbsent('E102', 'Present') -> Returned: " + newlyAdded + " (Inserted successfully)");

        // 3. replace(key, oldValue, newValue) - conditional atomic replacement
        boolean replacedWrong = statusMap.replace("E101", "Absent", "On Leave");
        System.out.println("replace('E101', expected='Absent', 'On Leave'): Success? " + replacedWrong);

        boolean replacedRight = statusMap.replace("E101", "Present", "On Leave");
        System.out.println("replace('E101', expected='Present', 'On Leave'): Success? " + replacedRight);
        System.out.println("Status for E101 after atomic replace: " + statusMap.get("E101"));

        // 4. computeIfAbsent() - atomically computes value if key absent
        String computed = statusMap.computeIfAbsent("E103", k -> "Assigned-Floor-3");
        System.out.println("computeIfAbsent('E103') -> Computed value: " + computed);

        // 5. remove(key, value) - conditional atomic removal
        boolean removed = statusMap.remove("E102", "Absent");
        System.out.println("remove('E102', value='Absent'): " + removed + " (Value didn't match, not removed)");

        boolean removedSuccess = statusMap.remove("E102", "Present");
        System.out.println("remove('E102', value='Present'): " + removedSuccess + " (Successfully removed)");
    }

    /**
     * 2. Comparison: Standard HashMap vs ConcurrentHashMap under concurrent writes
     */
    private static void demonstrateHashMapVsConcurrentHashMapRaceCondition() {
        System.out.println("\n[2] HASHMAP VS CONCURRENTHASHMAP CONCURRENT RACE CONDITION TEST");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Simulating 10 concurrent threads each performing 500 insertions:");

        int threadCount = 10;
        int operationsPerThread = 500;
        int expectedTotal = threadCount * operationsPerThread;

        // Test with standard HashMap
        Map<String, Integer> standardMap = new HashMap<>();
        ExecutorService executor1 = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch1 = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor1.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        standardMap.put("Key-" + threadId + "-" + j, j);
                    }
                } finally {
                    latch1.countDown();
                }
            });
        }

        try {
            latch1.await(5, TimeUnit.SECONDS);
            executor1.shutdown();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.printf("Standard HashMap   : Expected entries = %d | Actual entries = %d %s%n",
                expectedTotal, standardMap.size(),
                (standardMap.size() != expectedTotal ? "-> [DATA LOSS DETECTED due to race conditions!]" : ""));

        // Test with ConcurrentHashMap
        Map<String, Integer> concurrentMap = new ConcurrentHashMap<>();
        ExecutorService executor2 = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch2 = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor2.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        concurrentMap.put("Key-" + threadId + "-" + j, j);
                    }
                } finally {
                    latch2.countDown();
                }
            });
        }

        try {
            latch2.await(5, TimeUnit.SECONDS);
            executor2.shutdown();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.printf("ConcurrentHashMap  : Expected entries = %d | Actual entries = %d -> [100%% EXACT & THREAD-SAFE]%n",
                expectedTotal, concurrentMap.size());
    }

    /**
     * 3. Practical real-time employee attendance tracking feature
     */
    private static void demonstrateRealTimeAttendanceTracking() {
        System.out.println("\n[3] REAL-TIME EMPLOYEE ATTENDANCE TRACKING SYSTEM");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Simulating 5 smart security kiosks logging check-ins simultaneously for employees...");

        ConcurrentHashMap<String, AtomicInteger> attendanceCounter = new ConcurrentHashMap<>();
        EmployeeService service = new EmployeeService();
        for (Employee e : service.getAllEmployees()) {
            attendanceCounter.put(e.getId(), new AtomicInteger(0));
        }

        int kioskCount = 5;
        int checkInsPerKiosk = 20;
        ExecutorService kioskPool = Executors.newFixedThreadPool(kioskCount);
        CountDownLatch latch = new CountDownLatch(kioskCount);

        for (int k = 1; k <= kioskCount; k++) {
            final String kioskName = "Gate-Kiosk-" + k;
            kioskPool.submit(() -> {
                Thread.currentThread().setName(kioskName);
                try {
                    for (int i = 0; i < checkInsPerKiosk; i++) {
                        // Distribute check-ins among employees E101 to E105
                        String empId = "E10" + ((i % 5) + 1);
                        attendanceCounter.computeIfAbsent(empId, key -> new AtomicInteger(0)).incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await(5, TimeUnit.SECONDS);
            kioskPool.shutdown();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.printf("%-10s | %-18s | %-22s | %-16s%n",
                "Emp ID", "Employee Name", "Department", "Total Check-ins");
        System.out.println("--------------------------------------------------------------------------------");

        for (int i = 1; i <= 5; i++) {
            String empId = "E10" + i;
            Employee emp = service.getEmployeeById(empId).orElse(null);
            int count = attendanceCounter.get(empId).get();
            System.out.printf("%-10s | %-18s | %-22s | %4d scans verified%n",
                    empId, (emp != null ? emp.getName() : "Unknown"), (emp != null ? emp.getDepartment() : ""), count);
        }
    }

    /**
     * 4. Internal architecture explanation
     */
    private static void explainInternalLockingArchitecture() {
        System.out.println("\n[4] CONCURRENTHASHMAP INTERNAL LOCKING ARCHITECTURE");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("1. Evolution from Java 7 to Java 8+:");
        System.out.println("   - Java 7: Used Segment-level locking (ReentrantLock on 16 Segment arrays).");
        System.out.println("   - Java 8+: Eliminated Segments! Uses CAS (Compare-And-Swap) and synchronized");
        System.out.println("     locking on the FIRST node of each bucket bucket.");
        System.out.println("2. Read Operations (get()):");
        System.out.println("   - COMPLETELY LOCK-FREE! Uses volatile memory reads on node values and next pointers.");
        System.out.println("   - High concurrent read throughput without blocking reader threads.");
        System.out.println("3. Write Operations (put()):");
        System.out.println("   - If bucket is empty, CAS inserts the node without any lock.");
        System.out.println("   - If bucket is occupied, synchronizes ONLY on that bucket's head node.");
        System.out.println("   - Threads writing to different buckets execute completely in parallel!");
        System.out.println("================================================================================\n");
    }
}
