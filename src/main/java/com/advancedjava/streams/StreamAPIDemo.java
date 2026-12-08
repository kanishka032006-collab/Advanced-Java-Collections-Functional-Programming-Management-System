package com.advancedjava.streams;

import com.advancedjava.model.Student;
import com.advancedjava.service.StudentService;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * MODULE 6: Stream API and Collectors Demonstration
 * 
 * Demonstrates:
 * - Stream creation: Stream.of, Collection.stream, Arrays.stream
 * - Intermediate operations: filter, map, sorted, distinct, limit, skip
 * - Terminal operations: reduce, forEach, collect
 * - Advanced Collectors: toList, toSet, groupingBy, partitioningBy, counting, averagingDouble, summingDouble
 * - Complete Student Performance Analytics feature:
 *     * Top-scoring students
 *     * Overall & department-level average marks
 *     * Department-wise grouping & student counts
 *     * Pass / Fail partitioning
 *     * Comprehensive executive performance report
 */
public class StreamAPIDemo {

    public static void run() {
        System.out.println("================================================================================");
        System.out.println("                   MODULE 6: STREAM API & COLLECTORS DEMO                       ");
        System.out.println("================================================================================");

        demonstrateStreamCreation();
        demonstrateIntermediateOperations();
        demonstrateTerminalOperationsAndReduction();
        demonstrateCollectorsToolkit();
        demonstrateStudentPerformanceAnalytics();
    }

    /**
     * 1. Stream Creation Sources
     */
    private static void demonstrateStreamCreation() {
        System.out.println("\n[1] STREAM CREATION MECHANISMS");
        System.out.println("--------------------------------------------------------------------------------");

        // 1. From Collection
        List<String> list = List.of("Computer Science", "Information Technology", "Mechanical");
        Stream<String> s1 = list.stream();
        System.out.println("1. From List: " + s1.collect(Collectors.joining(", ")));

        // 2. From Stream.of()
        Stream<Integer> s2 = Stream.of(95, 88, 72, 64, 50);
        System.out.println("2. From Stream.of(): " + s2.map(String::valueOf).collect(Collectors.joining(", ")));

        // 3. From Array
        String[] arr = {"A+", "A", "B", "C", "D", "F"};
        Stream<String> s3 = Arrays.stream(arr);
        System.out.println("3. From Arrays.stream(): " + s3.collect(Collectors.joining(" -> ")));
    }

    /**
     * 2. Intermediate Operations: filter, map, sorted, distinct, limit, skip
     */
    private static void demonstrateIntermediateOperations() {
        System.out.println("\n[2] INTERMEDIATE OPERATIONS (filter, map, sorted, distinct, limit, skip)");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Intermediate operations are LAZY: they are not executed until a terminal operation is called.\n");

        List<Student> students = StudentService.createFreshSampleList();

        // Pipeline: filter marks >= 70 -> map to uppercase department -> distinct -> sort
        List<String> deptsWithHighPerformers = students.stream()
                .filter(s -> s.getMarks() >= 70.0)
                .map(s -> s.getDepartment().toUpperCase())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        System.out.println("Distinct Departments with High Performers (Marks >= 70): " + deptsWithHighPerformers);

        // Limit and Skip demonstration on students sorted by marks descending
        System.out.println("\nTop Scorers (limit 3):");
        students.stream()
                .sorted(Comparator.comparingDouble(Student::getMarks).reversed())
                .limit(3)
                .forEach(s -> System.out.printf("  Top 3: %-16s | Marks: %5.1f%n", s.getName(), s.getMarks()));

        System.out.println("\nNext Runners-up (skip 3, limit 2):");
        students.stream()
                .sorted(Comparator.comparingDouble(Student::getMarks).reversed())
                .skip(3)
                .limit(2)
                .forEach(s -> System.out.printf("  Rank 4-5: %-16s | Marks: %5.1f%n", s.getName(), s.getMarks()));
    }

    /**
     * 3. Terminal Operations: reduce, forEach, collect
     */
    private static void demonstrateTerminalOperationsAndReduction() {
        System.out.println("\n[3] TERMINAL OPERATIONS & REDUCTION (reduce, forEach, collect)");
        System.out.println("--------------------------------------------------------------------------------");

        List<Student> students = StudentService.createFreshSampleList();

        // 1. reduce() to calculate total marks across all students
        double totalMarks = students.stream()
                .map(Student::getMarks)
                .reduce(0.0, Double::sum);

        System.out.printf("Total Aggregate Marks (using reduce): %.2f%n", totalMarks);

        // 2. reduce() to find student with maximum marks
        Student highestScorer = students.stream()
                .reduce((s1, s2) -> s1.getMarks() >= s2.getMarks() ? s1 : s2)
                .orElse(null);

        System.out.println("Highest Scoring Student (using reduce): " + 
                (highestScorer != null ? highestScorer.getName() + " (" + highestScorer.getMarks() + ")" : "None"));
    }

    /**
     * 4. Comprehensive Collectors Showcase
     */
    private static void demonstrateCollectorsToolkit() {
        System.out.println("\n[4] ADVANCED COLLECTORS TOOLKIT (groupingBy, partitioningBy, counting, averaging)");
        System.out.println("--------------------------------------------------------------------------------");

        List<Student> students = StudentService.createFreshSampleList();

        // 1. Collectors.toList() and Collectors.toSet()
        List<String> studentNames = students.stream()
                .map(Student::getName)
                .collect(Collectors.toList());
        System.out.println("Student Names (toList): " + studentNames);

        Set<String> uniqueDepartments = students.stream()
                .map(Student::getDepartment)
                .collect(Collectors.toSet());
        System.out.println("Unique Departments (toSet): " + uniqueDepartments);

        // 2. Collectors.groupingBy(): Group students by Department
        Map<String, List<Student>> deptGroups = students.stream()
                .collect(Collectors.groupingBy(Student::getDepartment));
        System.out.println("\nGrouping by Department (groupingBy):");
        deptGroups.forEach((dept, list) -> 
                System.out.printf("  %-22s -> %d students%n", dept, list.size()));

        // 3. Collectors.groupingBy() with downstream Collectors.counting()
        Map<String, Long> deptCounts = students.stream()
                .collect(Collectors.groupingBy(Student::getDepartment, Collectors.counting()));
        System.out.println("\nDepartment Counts (groupingBy + counting): " + deptCounts);

        // 4. Collectors.groupingBy() with downstream Collectors.averagingDouble()
        Map<String, Double> deptAverages = students.stream()
                .collect(Collectors.groupingBy(Student::getDepartment, Collectors.averagingDouble(Student::getMarks)));
        System.out.println("\nDepartment Average Marks (groupingBy + averagingDouble):");
        deptAverages.forEach((dept, avg) -> System.out.printf("  %-22s -> %5.2f marks%n", dept, avg));

        // 5. Collectors.partitioningBy(): Separate Pass (>= 50) and Fail (< 50)
        Map<Boolean, List<Student>> passFailPartition = students.stream()
                .collect(Collectors.partitioningBy(Student::isPassed));
        System.out.println("\nPartitioning by Pass/Fail (partitioningBy):");
        System.out.println("  Passed Students: " + passFailPartition.get(true).size());
        System.out.println("  Failed Students: " + passFailPartition.get(false).size());
    }

    /**
     * 5. Practical Student Performance Analytics Feature
     */
    private static void demonstrateStudentPerformanceAnalytics() {
        System.out.println("\n[5] PRACTICAL STUDENT PERFORMANCE ANALYTICS REPORT");
        System.out.println("================================================================================");

        List<Student> students = StudentService.createFreshSampleList();

        // Calculate key metrics
        double overallAvg = students.stream()
                .collect(Collectors.averagingDouble(Student::getMarks));

        double totalMarksSum = students.stream()
                .collect(Collectors.summingDouble(Student::getMarks));

        List<Student> top3 = students.stream()
                .sorted(Comparator.comparingDouble(Student::getMarks).reversed())
                .limit(3)
                .collect(Collectors.toList());

        Map<String, Long> countPerDept = students.stream()
                .collect(Collectors.groupingBy(Student::getDepartment, Collectors.counting()));

        Map<Boolean, List<Student>> passFail = students.stream()
                .collect(Collectors.partitioningBy(Student::isPassed));

        System.out.println("                   UNIVERSITY PERFORMANCE EXECUTIVE DASHBOARD                  ");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("  Total Students Evaluated : %d%n", students.size());
        System.out.printf("  Overall Average Marks    : %5.2f%n", overallAvg);
        System.out.printf("  Total Sum of All Marks   : %5.2f%n", totalMarksSum);
        System.out.printf("  Passed Count             : %d (%.1f%%)%n", 
                passFail.get(true).size(), (passFail.get(true).size() * 100.0 / students.size()));
        System.out.printf("  Failed / Backlog Count   : %d (%.1f%%)%n", 
                passFail.get(false).size(), (passFail.get(false).size() * 100.0 / students.size()));

        System.out.println("\n--- TOP 3 UNIVERSITY GOLD MEDALISTS ---");
        int rank = 1;
        for (Student s : top3) {
            System.out.printf("  #%d: %-16s | %-20s | Marks: %5.1f | Grade: %s%n",
                    rank++, s.getName(), s.getDepartment(), s.getMarks(), s.getGrade());
        }

        System.out.println("\n--- DEPARTMENT ENROLLMENT BREAKDOWN ---");
        countPerDept.forEach((dept, count) -> 
                System.out.printf("  %-24s: %2d enrolled%n", dept, count));

        System.out.println("\n--- STUDENTS REQUIRING REMEDIAL INTERVENTION ---");
        passFail.get(false).forEach(s -> 
                System.out.printf("  [ALERT] ID: %-5s | %-16s | Dept: %-18s | Marks: %5.1f%n",
                        s.getId(), s.getName(), s.getDepartment(), s.getMarks()));
        System.out.println("================================================================================\n");
    }
}
