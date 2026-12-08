package com.advancedjava.iterator;

import com.advancedjava.model.Student;
import com.advancedjava.service.StudentService;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * MODULE 3: Fail-Fast vs Fail-Safe Iterators Demonstration
 * 
 * Demonstrates:
 * - Iterator and ListIterator mechanics
 * - ConcurrentModificationException and internal modCount tracking
 * - Fail-Fast iterator behavior using ArrayList
 * - Safe element removal via Iterator.remove()
 * - Bi-directional navigation using ListIterator
 * - Weakly consistent iterator behavior using ConcurrentHashMap
 * - Snapshot iterator behavior using CopyOnWriteArrayList
 * - Technical clarification: "Fail-Safe" is an informal term; official terms are Weakly Consistent & Snapshot iterators
 * - Student record management feature demonstrating iterator behavior
 */
public class IteratorDemo {

    public static void run() {
        System.out.println("================================================================================");
        System.out.println("             MODULE 3: FAIL-FAST VS FAIL-SAFE ITERATORS DEMO                    ");
        System.out.println("================================================================================");

        demonstrateFailFastBehavior();
        demonstrateProperIteratorRemoval();
        demonstrateListIteratorCapabilities();
        demonstrateWeaklyConsistentIterator();
        demonstrateCopyOnWriteSnapshotIterator();
        explainTerminologyDifference();
        demonstrateStudentRecordManagement();
    }

    /**
     * 1. Fail-Fast demonstration with ArrayList causing ConcurrentModificationException
     */
    private static void demonstrateFailFastBehavior() {
        System.out.println("\n[1] FAIL-FAST ITERATOR DEMO (ArrayList & ConcurrentModificationException)");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("ArrayList maintains an internal 'modCount' counter incremented on every structural change.");
        System.out.println("The iterator records 'expectedModCount = modCount' when instantiated.");
        System.out.println("If expectedModCount != modCount during next() or hasNext(), it immediately fails fast!\n");

        List<Student> list = new ArrayList<>(StudentService.createFreshSampleList());
        System.out.println("Initial student list count: " + list.size());
        System.out.println("Attempting to add a new student while iterating using standard for-each...");

        try {
            for (Student s : list) {
                if ("S102".equals(s.getId())) {
                    System.out.println("  Modifying list structurally via list.add() during iteration...");
                    list.add(new Student("S999", "Intruder Student", "General", 50.0));
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("  -> [CAUGHT EXPECTED EXCEPTION]: " + e.getClass().getName());
            System.out.println("  -> Explanation: The iterator detected modCount divergence and failed fast to protect data integrity.");
        }
    }

    /**
     * 2. Proper structural modification using Iterator.remove()
     */
    private static void demonstrateProperIteratorRemoval() {
        System.out.println("\n[2] SAFE ELEMENT REMOVAL VIA ITERATOR.REMOVE()");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Iterator.remove() updates both list's modCount AND iterator's expectedModCount, keeping them synchronized.");

        List<Student> list = new ArrayList<>(StudentService.createFreshSampleList());
        System.out.println("List size before filtering failed students: " + list.size());

        Iterator<Student> it = list.iterator();
        int removedCount = 0;
        while (it.hasNext()) {
            Student s = it.next();
            if (!s.isPassed()) { // Failed student
                System.out.printf("  Safely removing failing student: %-5s (%-14s | Marks: %.1f)%n",
                        s.getId(), s.getName(), s.getMarks());
                it.remove(); // Thread-safe / modCount-safe within single thread
                removedCount++;
            }
        }

        System.out.println("Removed " + removedCount + " failing students successfully.");
        System.out.println("List size after safe removal: " + list.size() + " (No ConcurrentModificationException thrown!)");
    }

    /**
     * 3. ListIterator bidirectional navigation and modification
     */
    private static void demonstrateListIteratorCapabilities() {
        System.out.println("\n[3] LISTITERATOR BI-DIRECTIONAL NAVIGATION & IN-PLACE MODIFICATION");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("ListIterator is specialized for Lists: allows bidirectional traversal, add(), and set().");

        List<String> codes = new ArrayList<>(List.of("DEPT-CS", "DEPT-IT", "DEPT-ECE", "DEPT-MECH"));
        ListIterator<String> listIt = codes.listIterator();

        System.out.println("Traversing Forward:");
        while (listIt.hasNext()) {
            int nextIdx = listIt.nextIndex();
            String code = listIt.next();
            System.out.println("  Index [" + nextIdx + "]: " + code);
            // Replace DEPT-ECE with DEPT-EE
            if ("DEPT-ECE".equals(code)) {
                listIt.set("DEPT-EEE (Updated)");
            }
        }

        System.out.println("\nTraversing Backward:");
        while (listIt.hasPrevious()) {
            int prevIdx = listIt.previousIndex();
            String code = listIt.previous();
            System.out.println("  Index [" + prevIdx + "]: " + code);
        }
    }

    /**
     * 4. Weakly consistent iterator behavior in ConcurrentHashMap
     */
    @SuppressWarnings("WhileLoopReplaceableByForEach")
    private static void demonstrateWeaklyConsistentIterator() {
        System.out.println("\n[4] WEAKLY CONSISTENT ITERATOR (ConcurrentHashMap)");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("ConcurrentHashMap iterators do NOT throw ConcurrentModificationException.");
        System.out.println("They are WEAKLY CONSISTENT: safe against concurrent modifications, may or may not reflect updates.");

        ConcurrentHashMap<String, String> deptMap = new ConcurrentHashMap<>();
        deptMap.put("S101", "Computer Science");
        deptMap.put("S102", "Information Technology");
        deptMap.put("S103", "Electronics");

        System.out.println("Iterating over ConcurrentHashMap and simultaneously adding new entry 'S104'...");
        Iterator<String> keyIt = deptMap.keySet().iterator();
        while (keyIt.hasNext()) {
            String key = keyIt.next();
            System.out.println("  Encountered Key: " + key + " -> " + deptMap.get(key));
            if ("S102".equals(key)) {
                System.out.println("    -> Dynamically inserting 'S104' while iterating...");
                deptMap.put("S104", "Mechanical");
            }
        }
        System.out.println("Iteration finished seamlessly without exception! Final map size: " + deptMap.size());
    }

    /**
     * 5. Snapshot iterator with CopyOnWriteArrayList
     */
    private static void demonstrateCopyOnWriteSnapshotIterator() {
        System.out.println("\n[5] SNAPSHOT ITERATOR (CopyOnWriteArrayList)");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("CopyOnWriteArrayList creates an immutable snapshot of the backing array for the iterator.");
        System.out.println("Any modification creates a brand new copy of the array; the iterator continues traversing its snapshot untouched.");

        CopyOnWriteArrayList<String> cowList = new CopyOnWriteArrayList<>(List.of("Alpha", "Beta", "Gamma"));
        System.out.println("Original CopyOnWriteArrayList: " + cowList);

        System.out.println("Traversing snapshot and mutating list:");
        for (String item : cowList) {
            System.out.println("  Iterating item: " + item);
            if ("Beta".equals(item)) {
                System.out.println("    -> Mutating list: cowList.add('Delta-New')");
                cowList.add("Delta-New");
            }
        }
        System.out.println("Iterator finished based on snapshot. Current list state: " + cowList);
    }

    /**
     * 6. Clarification of terminology
     */
    private static void explainTerminologyDifference() {
        System.out.println("\n[6] TECHNICAL CLARIFICATION: FAIL-SAFE VS WEAKLY CONSISTENT");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  * 'Fail-Fast': Formal Java concept. Throws ConcurrentModificationException immediately");
        System.out.println("    when a collection is structurally modified during iteration (ArrayList, HashMap, HashSet).");
        System.out.println("  * 'Fail-Safe': INFORMAL industry colloquialism. It is not an official Java terminology!");
        System.out.println("  * Official Java Terminology:");
        System.out.println("      1. 'Weakly Consistent': iterators in java.util.concurrent (e.g. ConcurrentHashMap)");
        System.out.println("         can proceed without throwing exceptions and reflect state at/since iterator creation.");
        System.out.println("      2. 'Snapshot Iterator': iterators in CopyOnWriteArrayList traverse an immutable point-in-time");
        System.out.println("         array snapshot, completely insulated from subsequent modifications.");
    }

    /**
     * 7. Practical Student Record Management Feature
     */
    private static void demonstrateStudentRecordManagement() {
        System.out.println("\n[7] PRACTICAL STUDENT RECORD AUDIT FEATURE");
        System.out.println("--------------------------------------------------------------------------------");

        List<Student> activeStudents = new ArrayList<>(StudentService.createFreshSampleList());
        System.out.printf("Total enrolled students before audit: %d%n", activeStudents.size());

        // Safe audit: Flag failing students (< 50 marks) and place them on academic probation list
        List<Student> probationList = new ArrayList<>();
        Iterator<Student> auditIterator = activeStudents.iterator();

        while (auditIterator.hasNext()) {
            Student s = auditIterator.next();
            if (s.getMarks() < 50.0) {
                probationList.add(s);
                auditIterator.remove(); // Safely remove from active cohort
            }
        }

        System.out.printf("Audit Complete: %d active students remain in good standing, %d moved to probation.%n",
                activeStudents.size(), probationList.size());

        System.out.println("\nStudents on Academic Probation:");
        for (Student s : probationList) {
            System.out.printf("  [PROBATION] ID: %-5s | Name: %-16s | Marks: %5.1f | Grade: %s%n",
                    s.getId(), s.getName(), s.getMarks(), s.getGrade());
        }
        System.out.println("================================================================================\n");
    }
}
