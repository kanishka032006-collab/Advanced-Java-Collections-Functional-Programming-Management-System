package com.advancedjava.parallel;

import com.advancedjava.model.Employee;
import com.advancedjava.service.EmployeeService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

/**
 * MODULE 8: Parallel Streams Demonstration
 * 
 * Demonstrates:
 * - Sequential streams vs Parallel streams
 * - Common ForkJoinPool architecture & parallelism inspection
 * - Thread identification during parallel processing (ForkJoinPool.commonPool-worker-X)
 * - Benchmark performance comparison using System.nanoTime() on small vs large datasets
 * - Employee salary and tax analysis feature
 * - Comprehensive technical analysis: why parallel streams are NOT always faster (Amdahl's Law, N*Q rule)
 */
public class ParallelStreamDemo {

    public static void run() {
        System.out.println("================================================================================");
        System.out.println("                   MODULE 8: PARALLEL STREAMS DEMONSTRATION                     ");
        System.out.println("================================================================================");

        inspectForkJoinPoolArchitecture();
        demonstrateThreadIdentification();
        compareSmallDatasetPerformance();
        compareLargeDatasetPerformance();
        explainWhenToUseParallelStreams();
    }

    /**
     * 1. Inspect Common ForkJoinPool Architecture
     */
    private static void inspectForkJoinPoolArchitecture() {
        System.out.println("\n[1] FORKJOINPOOL ARCHITECTURE & PARALLELISM LEVEL");
        System.out.println("--------------------------------------------------------------------------------");

        int availableCores = Runtime.getRuntime().availableProcessors();
        int commonPoolParallelism = ForkJoinPool.commonPool().getParallelism();
        int poolSize = ForkJoinPool.commonPool().getPoolSize();

        System.out.printf("  Hardware CPU Cores Available : %d%n", availableCores);
        System.out.printf("  ForkJoinPool Parallelism     : %d (Default is Runtime Cores - 1)%n", commonPoolParallelism);
        System.out.printf("  Current Active Pool Size     : %d%n", poolSize);
        System.out.println("  How it works: Parallel streams use work-stealing algorithm across this shared pool.");
    }

    /**
     * 2. Thread Identification during Parallel Processing
     */
    private static void demonstrateThreadIdentification() {
        System.out.println("\n[2] THREAD IDENTIFICATION (Sequential vs Parallel Stream)");
        System.out.println("--------------------------------------------------------------------------------");

        List<String> tasks = List.of("Task-A", "Task-B", "Task-C", "Task-D", "Task-E", "Task-F");

        System.out.println("Sequential Stream Execution:");
        tasks.stream().forEach(task -> 
                System.out.printf("  Sequential -> %-8s executed by [%s]%n", task, Thread.currentThread().getName()));

        System.out.println("\nParallel Stream Execution (Notice distinct ForkJoinPool worker threads):");
        tasks.parallelStream().forEach(task -> 
                System.out.printf("  Parallel   -> %-8s executed by [%s]%n", task, Thread.currentThread().getName()));
    }

    /**
     * 3. Performance Benchmark on Small Dataset (12 Employees)
     */
    private static void compareSmallDatasetPerformance() {
        System.out.println("\n[3] PERFORMANCE BENCHMARK: SMALL DATASET (12 Employees)");
        System.out.println("--------------------------------------------------------------------------------");

        EmployeeService service = new EmployeeService();
        List<Employee> smallList = service.getAllEmployees();

        // Sequential benchmark
        long startSeq = System.nanoTime();
        double totalSalarySeq = smallList.stream()
                .mapToDouble(Employee::getSalary)
                .sum();
        long endSeq = System.nanoTime();
        long timeSeq = endSeq - startSeq;

        // Parallel benchmark
        long startPar = System.nanoTime();
        double totalSalaryPar = smallList.parallelStream()
                .mapToDouble(Employee::getSalary)
                .sum();
        long endPar = System.nanoTime();
        long timePar = endPar - startPar;

        System.out.printf("  Sequential Time : %,10d ns | Total Salary: $%,.2f%n", timeSeq, totalSalarySeq);
        System.out.printf("  Parallel Time   : %,10d ns | Total Salary: $%,.2f%n", timePar, totalSalaryPar);
        System.out.println("  Observation: Sequential is frequently FASTER or comparable for small collections");
        System.out.println("               because thread scheduling, task splitting, and merging exceed the workload!");
    }

    /**
     * 4. Performance Benchmark on Large Dataset (500,000 Synthetic Employees)
     */
    private static void compareLargeDatasetPerformance() {
        System.out.println("\n[4] PERFORMANCE BENCHMARK: LARGE DATASET (500,000 Synthetic Records)");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Generating 500,000 synthetic employee records with complex tax computations...");

        int count = 500000;
        List<Employee> largeList = new ArrayList<>(count);
        String[] depts = {"Engineering", "Data Science", "Finance", "DevOps", "HR"};

        for (int i = 0; i < count; i++) {
            largeList.add(new Employee("E" + i, "Emp " + i, depts[i % depts.length], 50000.0 + (i % 100000)));
        }

        System.out.println("Benchmarking heavy computation: Progressive Tax Calculation across 500,000 records...");

        // Warm up JVM
        runTaxComputation(largeList.subList(0, 10000), false);
        runTaxComputation(largeList.subList(0, 10000), true);

        // Benchmark Sequential Stream
        long startSeq = System.nanoTime();
        double totalTaxSeq = runTaxComputation(largeList, false);
        long endSeq = System.nanoTime();
        long durationSeqMs = (endSeq - startSeq) / 1_000_000;

        // Benchmark Parallel Stream
        long startPar = System.nanoTime();
        double totalTaxPar = runTaxComputation(largeList, true);
        long endPar = System.nanoTime();
        long durationParMs = (endPar - startPar) / 1_000_000;

        System.out.printf("  Sequential Stream Execution Time : %4d ms (Total Tax: $%,.2f)%n", durationSeqMs, totalTaxSeq);
        System.out.printf("  Parallel Stream Execution Time   : %4d ms (Total Tax: $%,.2f)%n", durationParMs, totalTaxPar);

        if (durationSeqMs > 0 && durationParMs > 0) {
            double speedup = (double) durationSeqMs / durationParMs;
            System.out.printf("  -> [PARALLEL SPEEDUP FACTOR]: %.2fx faster utilizing multi-core parallelism!%n", speedup);
        }
    }

    /**
     * Computes a simulated non-trivial progressive tax calculation per employee.
     */
    private static double runTaxComputation(List<Employee> list, boolean parallel) {
        var stream = parallel ? list.parallelStream() : list.stream();
        return stream.mapToDouble(e -> {
            double s = e.getSalary();
            // Complex simulated progressive tax math
            double tax = 0.0;
            for (int k = 0; k < 15; k++) {
                tax += Math.sqrt(s * 0.15) + Math.sin(k);
            }
            return tax;
        }).sum();
    }

    /**
     * 5. Technical Explanation: When to Use Parallel Streams
     */
    private static void explainWhenToUseParallelStreams() {
        System.out.println("\n[5] TECHNICAL GUIDELINES: WHEN TO USE PARALLEL STREAMS");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  1. The N * Q Rule (Doug Lea):");
        System.out.println("     - N = Number of elements in dataset.");
        System.out.println("     - Q = Computation cost per element.");
        System.out.println("     - Parallel streams provide measurable benefits only when N * Q > 10,000!");
        System.out.println("  2. Data Structure Splitting Efficiency:");
        System.out.println("     - EXCELLENT: ArrayList, arrays, IntStream.range() -> O(1) split without overhead.");
        System.out.println("     - POOR: LinkedList, Stream.iterate() -> O(n) split, destroys parallelism benefits.");
        System.out.println("  3. Non-Interference and Statelessness:");
        System.out.println("     - Operations must be stateless and side-effect free (NO shared mutable state).");
        System.out.println("  4. ForkJoinPool Blocking Hazards:");
        System.out.println("     - Never run blocking I/O (database, network HTTP, file writes) in parallel streams,");
        System.out.println("       because it can starve the shared ForkJoinPool.commonPool across the entire JVM!");
        System.out.println("================================================================================\n");
    }
}
