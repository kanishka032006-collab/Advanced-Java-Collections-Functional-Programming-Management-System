package com.advancedjava.hashmap;

import com.advancedjava.model.Employee;
import com.advancedjava.service.EmployeeService;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * MODULE 1: HashMap Internal Working Demonstration
 * 
 * Demonstrates:
 * - HashMap creation, put(), get(), remove(), containsKey()
 * - Hashing mechanism: hashCode(), bit spreading: (h ^ (h >>> 16))
 * - Bucket index calculation: index = (n - 1) & hash
 * - Contract between hashCode() and equals()
 * - Collision handling via separate chaining (LinkedList / Tree)
 * - Treeification concept (TREEIFY_THRESHOLD = 8, MIN_TREEIFY_CAPACITY = 64)
 * - Load factor (0.75f), initial capacity (16), resizing & rehashing
 * - Practical Employee ID and Employee Details management feature
 */
public class HashMapDemo {

    /**
     * Custom key class designed to simulate controlled hash collisions
     * while demonstrating the critical contract between hashCode() and equals().
     */
    public static class EmployeeKey {
        private final String employeeId;
        private final int fixedHashCode; // Allows simulating deliberate bucket collisions

        public EmployeeKey(String employeeId) {
            this.employeeId = employeeId;
            this.fixedHashCode = -1; // Use standard hashing
        }

        public EmployeeKey(String employeeId, int simulatedHash) {
            this.employeeId = employeeId;
            this.fixedHashCode = simulatedHash;
        }

        public String getEmployeeId() {
            return employeeId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            EmployeeKey that = (EmployeeKey) o;
            return Objects.equals(employeeId, that.employeeId);
        }

        @Override
        public int hashCode() {
            // If simulated hash is set, return it to force collision into the same bucket
            if (fixedHashCode != -1) {
                return fixedHashCode;
            }
            return Objects.hash(employeeId);
        }

        @Override
        public String toString() {
            return "Key[" + employeeId + ", hash=" + hashCode() + "]";
        }
    }

    public static void run() {
        System.out.println("================================================================================");
        System.out.println("                   MODULE 1: HASHMAP INTERNAL WORKING                           ");
        System.out.println("================================================================================");

        demonstrateBasicOperations();
        demonstrateHashingAndBucketIndex();
        demonstrateHashCodeAndEqualsContract();
        demonstrateCollisionAndSeparateChaining();
        explainTreeificationAndResizing();
        demonstrateEmployeeManagementFeature();
    }

    /**
     * 1. Basic operations: put, get, containsKey, remove
     */
    private static void demonstrateBasicOperations() {
        System.out.println("\n[1] BASIC HASHMAP OPERATIONS (put, get, containsKey, remove)");
        System.out.println("--------------------------------------------------------------------------------");

        Map<String, Employee> employeeMap = new HashMap<>();

        Employee emp1 = new Employee("E101", "Priya Sharma", "Software Engineering", 125000.0);
        Employee emp2 = new Employee("E102", "Rajesh Kumar", "DevOps", 110000.0);
        Employee emp3 = new Employee("E103", "Neha Kapoor", "Human Resources", 72000.0);

        // put() operation
        employeeMap.put(emp1.getId(), emp1);
        employeeMap.put(emp2.getId(), emp2);
        employeeMap.put(emp3.getId(), emp3);
        System.out.println("Inserted 3 employees into HashMap. Map size: " + employeeMap.size());

        // get() operation
        Employee retrieved = employeeMap.get("E101");
        System.out.println("Retrieved by Key 'E101': " + (retrieved != null ? retrieved.getName() : "Not Found"));

        // containsKey()
        boolean hasKey = employeeMap.containsKey("E102");
        System.out.println("Contains key 'E102'? " + hasKey);

        // remove() operation
        Employee removed = employeeMap.remove("E103");
        System.out.println("Removed key 'E103': " + (removed != null ? removed.getName() : "None"));
        System.out.println("Contains key 'E103' after removal? " + employeeMap.containsKey("E103"));
        System.out.println("Current Map size: " + employeeMap.size());
    }

    /**
     * 2. Hashing mechanism and bucket index calculation
     */
    private static void demonstrateHashingAndBucketIndex() {
        System.out.println("\n[2] HASHING MECHANISM & BUCKET INDEX CALCULATION");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("How HashMap computes bucket index internally in Java:");
        System.out.println("  Step 1: Obtain key's hashCode(): int h = key.hashCode()");
        System.out.println("  Step 2: High-order bit spreading: hash = h ^ (h >>> 16)");
        System.out.println("          (Mixes top 16 bits with bottom 16 bits to prevent collisions on power-of-2 tables)");
        System.out.println("  Step 3: Bucket Index: index = (capacity - 1) & hash");
        System.out.println("          (Bitwise AND replaces slow modulo operator % when capacity is a power of 2)");

        int capacity = 16; // default initial capacity
        String[] sampleKeys = {"E101", "E102", "E103", "E104", "E105", "JavaKey", "DataKey"};

        System.out.printf("%n%-10s | %-12s | %-12s | %-14s | %-12s%n",
                "Key", "hashCode()", "hash Spread", "Binary (Last 4)", "Bucket Index");
        System.out.println("--------------------------------------------------------------------------------");

        for (String key : sampleKeys) {
            int h = key.hashCode();
            int hash = h ^ (h >>> 16);
            int index = (capacity - 1) & hash;
            String binaryLast4 = String.format("%4s", Integer.toBinaryString(hash & 0xF)).replace(' ', '0');

            System.out.printf("%-10s | %-12d | %-12d | %-14s | Bucket [%2d]%n",
                    key, h, hash, binaryLast4, index);
        }
    }

    /**
     * 3. Contract between hashCode() and equals()
     */
    private static void demonstrateHashCodeAndEqualsContract() {
        System.out.println("\n[3] HASHCODE() & EQUALS() CONTRACT");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Contract Rules:");
        System.out.println("  1. If o1.equals(o2) == true  => o1.hashCode() MUST EQUAL o2.hashCode().");
        System.out.println("  2. If o1.hashCode() == o2.hashCode() => o1.equals(o2) MAY be false (Collision).");
        System.out.println("  3. If equals() is overridden without hashCode(), get() returns null for equivalent keys!");

        // Demonstration of finding keys when hashCode & equals are properly implemented
        Map<EmployeeKey, String> map = new HashMap<>();
        EmployeeKey k1 = new EmployeeKey("EMP_ALPHA");
        map.put(k1, "Engineering Lead");

        // Lookup with another object having the SAME ID
        EmployeeKey k2 = new EmployeeKey("EMP_ALPHA");
        String val = map.get(k2);

        System.out.println("k1.equals(k2): " + k1.equals(k2));
        System.out.println("k1.hashCode() == k2.hashCode(): " + (k1.hashCode() == k2.hashCode()));
        System.out.println("Lookup using identical logical key (k2): " + val + " (Found successfully!)");
    }

    /**
     * 4. Collision handling and Separate Chaining
     */
    private static void demonstrateCollisionAndSeparateChaining() {
        System.out.println("\n[4] COLLISION HANDLING & SEPARATE CHAINING");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("When two distinct keys produce the EXACT SAME bucket index, a Collision occurs.");
        System.out.println("HashMap resolves this using Separate Chaining (LinkedList of Node<K,V>):");

        // Force 3 keys to have the exact same hash code (e.g. 42), leading to identical bucket index
        Map<EmployeeKey, String> collisionMap = new HashMap<>(16);
        EmployeeKey keyA = new EmployeeKey("EMP_COLLIDE_1", 42);
        EmployeeKey keyB = new EmployeeKey("EMP_COLLIDE_2", 42);
        EmployeeKey keyC = new EmployeeKey("EMP_COLLIDE_3", 42);

        collisionMap.put(keyA, "Senior Architect");
        collisionMap.put(keyB, "DevOps Engineer");
        collisionMap.put(keyC, "Security Analyst");

        int capacity = 16;
        int bucketA = (capacity - 1) & (keyA.hashCode() ^ (keyA.hashCode() >>> 16));
        int bucketB = (capacity - 1) & (keyB.hashCode() ^ (keyB.hashCode() >>> 16));
        int bucketC = (capacity - 1) & (keyC.hashCode() ^ (keyC.hashCode() >>> 16));

        System.out.println("Key A (" + keyA.getEmployeeId() + ") -> Bucket Index: " + bucketA);
        System.out.println("Key B (" + keyB.getEmployeeId() + ") -> Bucket Index: " + bucketB);
        System.out.println("Key C (" + keyC.getEmployeeId() + ") -> Bucket Index: " + bucketC);
        System.out.println("All 3 keys reside in Bucket [" + bucketA + "] as a linked list chain (Node -> Node -> Node).");

        // How get() works during collision:
        // 1. Compute bucket index -> jump directly to Bucket 10 in O(1).
        // 2. Traverse linked list nodes, checking (node.hash == hash && (node.key == key || key.equals(node.key))).
        System.out.println("Retrieving Key B: " + collisionMap.get(keyB) + " (Found using equals() traversal!)");
    }

    /**
     * 5. Treeification, Load Factor, and Resizing
     */
    private static void explainTreeificationAndResizing() {
        System.out.println("\n[5] TREEIFICATION, LOAD FACTOR, AND RESIZING CONCEPTS");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("1. Initial Capacity: Default is 16. Always a power of 2 (16, 32, 64, 128...).");
        System.out.println("2. Load Factor: Default is 0.75f (75%).");
        System.out.println("3. Resizing Threshold: capacity * loadFactor = 16 * 0.75 = 12 entries.");
        System.out.println("   When size > 12, capacity doubles from 16 to 32, and all keys are rehashed/re-indexed.");
        System.out.println("4. Treeification (Java 8+ Optimization):");
        System.out.println("   - If bucket collisions cause a linked list length to reach TREEIFY_THRESHOLD (8),");
        System.out.println("     and table capacity >= MIN_TREEIFY_CAPACITY (64),");
        System.out.println("     the LinkedList is transformed into a Red-Black Tree (TreeNode<K,V>).");
        System.out.println("   - Improves worst-case search time from O(n) linear scan to O(log n) tree lookup!");
        System.out.println("   - If elements are removed and bucket size drops to UNTREEIFY_THRESHOLD (6),");
        System.out.println("     the tree reverts back to a plain LinkedList.");
    }

    /**
     * 6. Practical Employee ID & Details Management Feature
     */
    private static void demonstrateEmployeeManagementFeature() {
        System.out.println("\n[6] PRACTICAL EMPLOYEE ID & DETAILS MANAGEMENT FEATURE");
        System.out.println("--------------------------------------------------------------------------------");

        EmployeeService service = new EmployeeService();
        Map<String, Employee> directory = new HashMap<>();

        // Populate map with sample employees
        for (Employee e : service.getAllEmployees()) {
            directory.put(e.getId(), e);
        }

        System.out.println("Populated Employee Directory HashMap with " + directory.size() + " records.");
        System.out.println("\nSample Lookups from HashMap Directory:");
        String[] testIds = {"E101", "E105", "E111", "E999"};

        for (String id : testIds) {
            Employee emp = directory.get(id);
            if (emp != null) {
                System.out.printf("  [FOUND] Key: %-5s => %-18s | %-20s | Salary: $%,10.2f%n",
                        id, emp.getName(), emp.getDepartment(), emp.getSalary());
            } else {
                System.out.printf("  [NOT FOUND] Key: %-5s => No matching employee in system%n", id);
            }
        }
        System.out.println("================================================================================\n");
    }
}
