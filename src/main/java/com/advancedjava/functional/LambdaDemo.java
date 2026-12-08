package com.advancedjava.functional;

import com.advancedjava.model.Employee;
import com.advancedjava.model.Student;
import com.advancedjava.service.EmployeeService;
import com.advancedjava.service.StudentService;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * MODULE 5: Lambda Expressions & Functional Interfaces Demonstration
 * 
 * Demonstrates:
 * - Lambda syntax and execution
 * - Built-in Functional Interfaces: Predicate, Function, Consumer, Supplier
 * - Custom Functional Interface definition with @FunctionalInterface
 * - Anonymous inner class vs Lambda expression (bytecode, scoping, conciseness)
 * - Practical employee filtering and student eligibility checking features
 */
public class LambdaDemo {

    /**
     * Custom Functional Interface to evaluate performance and award honors/bonuses.
     */
    @FunctionalInterface
    public interface PerformanceEvaluator<T> {
        String evaluate(T item, double threshold);

        // Default methods are allowed in functional interfaces without violating SAM rule
        default void logEvaluation(T item, double threshold) {
            System.out.println("  Evaluating " + item.toString() + " against threshold: " + threshold);
        }
    }

    public static void run() {
        System.out.println("================================================================================");
        System.out.println("         MODULE 5: LAMBDA EXPRESSIONS & FUNCTIONAL INTERFACES                   ");
        System.out.println("================================================================================");

        demonstrateAnonymousClassVsLambda();
        demonstrateBuiltInFunctionalInterfaces();
        demonstrateCustomFunctionalInterface();
        demonstrateStudentEligibilityAndEmployeeFiltering();
    }

    /**
     * 1. Comparison: Anonymous Inner Class vs Lambda Expression
     */
    @SuppressWarnings("Convert2Lambda")
    private static void demonstrateAnonymousClassVsLambda() {
        System.out.println("\n[1] ANONYMOUS INNER CLASS VS LAMBDA EXPRESSION");
        System.out.println("--------------------------------------------------------------------------------");

        Student sampleStudent = new Student("S101", "Aarav Sharma", "Computer Science", 94.5);

        // Approach A: Legacy Anonymous Inner Class
        Predicate<Student> anonymousPredicate = new Predicate<Student>() {
            @Override
            public boolean test(Student s) {
                return s.getMarks() >= 80.0;
            }
        };

        // Approach B: Modern Java Lambda Expression
        Predicate<Student> lambdaPredicate = s -> s.getMarks() >= 80.0;

        System.out.println("1. Syntax Comparison:");
        System.out.println("   - Anonymous Class requires 6 lines of boilerplate, creates new .class file at compile time.");
        System.out.println("   - Lambda is concise (s -> s.getMarks() >= 80.0), implemented via invokedynamic instruction.");
        System.out.println("2. Scoping Difference:");
        System.out.println("   - In Anonymous Class, 'this' refers to the anonymous class instance itself.");
        System.out.println("   - In Lambda, 'this' refers to the enclosing outer class instance (lexical scoping).");
        System.out.println("3. Evaluation Results:");
        System.out.println("   - Anonymous Predicate test: " + anonymousPredicate.test(sampleStudent));
        System.out.println("   - Lambda Predicate test   : " + lambdaPredicate.test(sampleStudent));
    }

    /**
     * 2. The Core 4 Built-in Functional Interfaces: Predicate, Function, Consumer, Supplier
     */
    private static void demonstrateBuiltInFunctionalInterfaces() {
        System.out.println("\n[2] STANDARD JAVA FUNCTIONAL INTERFACES (Predicate, Function, Consumer, Supplier)");
        System.out.println("--------------------------------------------------------------------------------");

        // 1. Predicate<T>: takes T, returns boolean (Condition testing)
        Predicate<Double> isDistinction = marks -> marks >= 75.0;
        System.out.println("Predicate<Double> (isDistinction for 82.5): " + isDistinction.test(82.5));
        System.out.println("Predicate<Double> (isDistinction for 65.0): " + isDistinction.test(65.0));

        // 2. Function<T, R>: takes T, returns R (Transformation)
        Function<Student, String> studentSummary = s -> 
                String.format("%s (%s) -> Grade: %s", s.getName(), s.getDepartment(), s.getGrade());
        Student testStudent = new Student("S104", "Ananya Verma", "Electronics", 91.0);
        System.out.println("Function<Student, String>: " + studentSummary.apply(testStudent));

        // 3. Consumer<T>: takes T, returns void (Action / Side effect)
        Consumer<Employee> salarySlipPrinter = e -> 
                System.out.printf("  [PAYSLIP] ID: %s | %-16s | Net Monthly: $%,.2f%n", 
                        e.getId(), e.getName(), (e.getSalary() / 12.0));
        Employee emp = new Employee("E101", "Priya Sharma", "Software Engineering", 125000.0);
        System.out.println("Consumer<Employee> Execution:");
        salarySlipPrinter.accept(emp);

        // 4. Supplier<T>: takes nothing, returns T (Factory / Lazy generation)
        Supplier<Student> defaultStudentSupplier = () -> 
                new Student("S_GUEST", "Guest Scholar", "Audit Department", 70.0);
        System.out.println("Supplier<Student> Generated: " + defaultStudentSupplier.get());
    }

    /**
     * 3. Custom Functional Interface Demonstration
     */
    private static void demonstrateCustomFunctionalInterface() {
        System.out.println("\n[3] CUSTOM FUNCTIONAL INTERFACE (@FunctionalInterface)");
        System.out.println("--------------------------------------------------------------------------------");

        // Implement custom functional interface with lambda
        PerformanceEvaluator<Student> studentHonorsEvaluator = (student, cutoff) -> {
            if (student.getMarks() >= cutoff) {
                return "DEAN'S HONORS LIST (Marks: " + student.getMarks() + " >= " + cutoff + ")";
            }
            return "STANDARD STANDING (Marks: " + student.getMarks() + " < " + cutoff + ")";
        };

        Student s1 = new Student("S101", "Aarav Sharma", "Computer Science", 94.5);
        Student s2 = new Student("S105", "Vikram Singh", "Mechanical", 62.0);

        System.out.println("Evaluating Student 1: " + s1.getName());
        System.out.println("  Result: " + studentHonorsEvaluator.evaluate(s1, 85.0));

        System.out.println("Evaluating Student 2: " + s2.getName());
        System.out.println("  Result: " + studentHonorsEvaluator.evaluate(s2, 85.0));
    }

    /**
     * 4. Practical Employee Filtering & Student Eligibility Checking Features
     */
    private static void demonstrateStudentEligibilityAndEmployeeFiltering() {
        System.out.println("\n[4] PRACTICAL APPLICATION: STUDENT ELIGIBILITY & EMPLOYEE FILTERING");
        System.out.println("--------------------------------------------------------------------------------");

        StudentService studentService = new StudentService();
        EmployeeService employeeService = new EmployeeService();

        // 1. Filter students who scored above 80 using Predicate
        System.out.println("Feature A: Filter Students Scored Above 80.0 Marks:");
        Predicate<Student> scoredAbove80 = s -> s.getMarks() > 80.0;
        List<Student> eliteStudents = filterList(studentService.getAllStudents(), scoredAbove80);

        eliteStudents.forEach(s -> System.out.printf("  [HIGH SCORER] %-16s | Marks: %5.1f | Dept: %s%n",
                s.getName(), s.getMarks(), s.getDepartment()));

        // 2. Filter employees by salary threshold ($120,000+) using Predicate
        System.out.println("\nFeature B: Filter Employees with Salary >= $120,000.00:");
        Predicate<Employee> highSalary = e -> e.getSalary() >= 120000.0;
        List<Employee> topEarners = filterList(employeeService.getAllEmployees(), highSalary);

        topEarners.forEach(e -> System.out.printf("  [EXECUTIVE PAY] %-16s | Salary: $%,10.2f | Dept: %s%n",
                e.getName(), e.getSalary(), e.getDepartment()));

        // 3. Chain Predicates using .and(), .or(), .negate()
        System.out.println("\nFeature C: Chained Predicates (Salary >= $100k AND Department == 'DevOps'):");
        Predicate<Employee> isDevOps = e -> "DevOps".equalsIgnoreCase(e.getDepartment());
        Predicate<Employee> highEarnDevOps = highSalary.and(isDevOps);

        List<Employee> devOpsLeaders = filterList(employeeService.getAllEmployees(), highEarnDevOps);
        devOpsLeaders.forEach(e -> System.out.printf("  [MATCH] %-16s | Salary: $%,10.2f | Dept: %s%n",
                e.getName(), e.getSalary(), e.getDepartment()));
        System.out.println("================================================================================\n");
    }

    /**
     * Generic higher-order filtering utility accepting any Predicate<T>
     */
    public static <T> List<T> filterList(List<T> list, Predicate<T> predicate) {
        List<T> filtered = new ArrayList<>();
        for (T item : list) {
            if (predicate.test(item)) {
                filtered.add(item);
            }
        }
        return filtered;
    }
}
