package com.advancedjava.methodreference;

import com.advancedjava.model.Employee;
import com.advancedjava.model.Student;
import com.advancedjava.service.EmployeeService;
import com.advancedjava.service.StudentService;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * MODULE 7: Method References Demonstration
 * 
 * Demonstrates:
 * - 4 Types of Method References:
 *     1. Reference to a Static Method (ClassName::staticMethod)
 *     2. Reference to an Instance Method of a Particular Object (instance::instanceMethod)
 *     3. Reference to an Instance Method of an Arbitrary Object of a type (ClassName::instanceMethod)
 *     4. Reference to a Constructor (ClassName::new)
 * - Side-by-side comparison between Lambda syntax and Method Reference syntax
 * - Practical application in Student and Employee display and processing operations
 */
public class MethodReferenceDemo {

    public static class Formatter {
        public void printStudentBanner(Student s) {
            System.out.printf("  [STUDENT BADGE] %-16s | Dept: %-18s | Grade: %s%n",
                    s.getName(), s.getDepartment(), s.getGrade());
        }

        public void printEmployeeBanner(Employee e) {
            System.out.printf("  [EMPLOYEE BADGE] %-16s | %-18s | Salary: $%,10.2f%n",
                    e.getName(), e.getDepartment(), e.getSalary());
        }
    }

    public static void run() {
        System.out.println("================================================================================");
        System.out.println("                   MODULE 7: METHOD REFERENCES DEMONSTRATION                    ");
        System.out.println("================================================================================");

        demonstrateStaticMethodReference();
        demonstrateParticularInstanceMethodReference();
        demonstrateArbitraryInstanceMethodReference();
        demonstrateConstructorReference();
        demonstrateAppliedOperations();
    }

    /**
     * Type 1: Reference to a Static Method (ClassName::staticMethod)
     */
    private static void demonstrateStaticMethodReference() {
        System.out.println("\n[1] TYPE 1: REFERENCE TO A STATIC METHOD (ClassName::staticMethod)");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Evaluating whether an employee is a high earner (>= $100k):");

        Employee emp = new Employee("E101", "Priya Sharma", "Software Engineering", 125000.0);

        // Lambda Syntax
        Predicate<Employee> lambdaRef = e -> Employee.isHighEarner(e);

        // Method Reference Syntax
        Predicate<Employee> methodRef = Employee::isHighEarner;

        System.out.println("  Lambda Syntax           : e -> Employee.isHighEarner(e)");
        System.out.println("  Method Reference Syntax : Employee::isHighEarner");
        System.out.println("  Result via Lambda       : " + lambdaRef.test(emp));
        System.out.println("  Result via Method Ref   : " + methodRef.test(emp));
    }

    /**
     * Type 2: Reference to an Instance Method of a Particular Object (instance::instanceMethod)
     */
    private static void demonstrateParticularInstanceMethodReference() {
        System.out.println("\n[2] TYPE 2: INSTANCE METHOD OF A PARTICULAR OBJECT (instance::method)");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Printing using an existing instance of Formatter:");

        Formatter formatter = new Formatter();
        Student sampleStudent = new Student("S101", "Aarav Sharma", "Computer Science", 94.5);

        // Lambda Syntax
        Consumer<Student> lambdaConsumer = s -> formatter.printStudentBanner(s);

        // Method Reference Syntax
        Consumer<Student> methodRefConsumer = formatter::printStudentBanner;

        System.out.println("  Lambda Syntax           : s -> formatter.printStudentBanner(s)");
        System.out.println("  Method Reference Syntax : formatter::printStudentBanner");
        System.out.println("  Execution via Lambda:");
        lambdaConsumer.accept(sampleStudent);
        System.out.println("  Execution via Method Ref:");
        methodRefConsumer.accept(sampleStudent);
    }

    /**
     * Type 3: Reference to an Instance Method of an Arbitrary Object (ClassName::instanceMethod)
     */
    private static void demonstrateArbitraryInstanceMethodReference() {
        System.out.println("\n[3] TYPE 3: INSTANCE METHOD OF AN ARBITRARY OBJECT (ClassName::method)");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Extracting student names and marks using arbitrary object invocation:");

        List<Student> students = StudentService.createFreshSampleList();

        // Lambda: s -> s.getName()
        // Method Reference: Student::getName
        List<String> names = students.stream()
                .limit(4)
                .map(Student::getName) // ClassName::instanceMethod
                .collect(Collectors.toList());

        System.out.println("  Extracted Names using Student::getName: " + names);

        // Another example: String::toUpperCase
        List<String> upperNames = names.stream()
                .map(String::toUpperCase) // ClassName::instanceMethod
                .collect(Collectors.toList());
        System.out.println("  Uppercased using String::toUpperCase   : " + upperNames);
    }

    /**
     * Type 4: Reference to a Constructor (ClassName::new)
     */
    private static void demonstrateConstructorReference() {
        System.out.println("\n[4] TYPE 4: CONSTRUCTOR REFERENCE (ClassName::new)");
        System.out.println("--------------------------------------------------------------------------------");

        // 1. Default constructor reference: Supplier<Student>
        Supplier<Student> defaultStudentFactory = Student::new;
        Student defaultStudent = defaultStudentFactory.get();
        System.out.println("  Created via Student::new (Supplier)   : " + defaultStudent);

        // 2. Collection constructor reference: Supplier<List<Student>>
        Supplier<List<Student>> listFactory = ArrayList::new;
        List<Student> emptyList = listFactory.get();
        System.out.println("  Created List via ArrayList::new       : " + emptyList.getClass().getName());
    }

    /**
     * 5. Practical Application in Student & Employee Display Operations
     */
    private static void demonstrateAppliedOperations() {
        System.out.println("\n[5] PRACTICAL APPLICATION IN STUDENT & EMPLOYEE PIPELINES");
        System.out.println("--------------------------------------------------------------------------------");

        StudentService studentService = new StudentService();
        EmployeeService employeeService = new EmployeeService();

        System.out.println("1. Filtering top students using static method reference (Student::isTopPerformer):");
        studentService.getAllStudents().stream()
                .filter(Student::isTopPerformer) // Static method reference
                .forEach(System.out::println);   // Instance method reference of System.out

        System.out.println("\n2. Filtering employees eligible for bonus (Employee::isEligibleForBonus):");
        employeeService.getAllEmployees().stream()
                .filter(Employee::isEligibleForBonus) // Arbitrary instance method reference
                .limit(3)
                .forEach(System.out::println);        // System.out::println
        System.out.println("================================================================================");
    }
}
