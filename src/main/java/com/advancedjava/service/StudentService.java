package com.advancedjava.service;

import com.advancedjava.model.Student;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for managing Student business operations, providing
 * preloaded sample datasets, and demonstrating Stream/Collection utilities.
 */
public class StudentService {
    private final List<Student> students = new ArrayList<>();

    public StudentService() {
        initSampleData();
    }

    private void initSampleData() {
        students.clear();
        students.add(new Student("S101", "Aarav Sharma", "Computer Science", 94.5));
        students.add(new Student("S102", "Diya Patel", "Information Technology", 88.0));
        students.add(new Student("S103", "Rohan Mehta", "Computer Science", 76.5));
        students.add(new Student("S104", "Ananya Verma", "Electronics", 91.0));
        students.add(new Student("S105", "Vikram Singh", "Mechanical", 62.0));
        students.add(new Student("S106", "Sneha Rao", "Information Technology", 43.5)); // Fail
        students.add(new Student("S107", "Kavita Reddy", "Civil", 82.5));
        students.add(new Student("S108", "Aditya Nair", "Electronics", 71.0));
        students.add(new Student("S109", "Pooja Joshi", "Computer Science", 85.0));
        students.add(new Student("S110", "Rahul Gupta", "Mechanical", 48.0)); // Fail
        students.add(new Student("S111", "Meera Sen", "Civil", 67.5));
        students.add(new Student("S112", "Ishaan Roy", "Information Technology", 95.0));
    }

    /**
     * Preloads at least 10 realistic, diverse student records.
     */
    public void loadSampleData() {
        initSampleData();
    }

    /**
     * Returns a fresh list of default sample students.
     */
    public static List<Student> createFreshSampleList() {
        StudentService temp = new StudentService();
        return new ArrayList<>(temp.getAllStudents());
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public Optional<Student> getStudentById(String id) {
        return students.stream()
                .filter(s -> s.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    public void addStudent(Student student) {
        if (student != null) {
            students.add(student);
        }
    }

    public boolean removeStudent(String id) {
        return students.removeIf(s -> s.getId().equalsIgnoreCase(id));
    }

    public List<Student> getStudentsScoredAbove(double threshold) {
        return students.stream()
                .filter(s -> s.getMarks() > threshold)
                .collect(Collectors.toList());
    }

    public double calculateAverageMarks() {
        return students.stream()
                .mapToDouble(Student::getMarks)
                .average()
                .orElse(0.0);
    }

    public Map<String, List<Student>> groupByDepartment() {
        return students.stream()
                .collect(Collectors.groupingBy(Student::getDepartment));
    }

    public Map<Boolean, List<Student>> partitionByPassFail() {
        return students.stream()
                .collect(Collectors.partitioningBy(Student::isPassed));
    }

    public void printAllStudents() {
        System.out.println("--------------------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-16s | %-22s | %-7s | %-5s | %-6s%n",
                "ID", "Student Name", "Department", "Marks", "Grade", "Result");
        System.out.println("--------------------------------------------------------------------------------------------------");
        for (Student s : students) {
            System.out.printf("%-6s | %-16s | %-22s | %7.1f | %-5s | %-6s%n",
                    s.getId(), s.getName(), s.getDepartment(), s.getMarks(), s.getGrade(), (s.isPassed() ? "PASS" : "FAIL"));
        }
        System.out.println("--------------------------------------------------------------------------------------------------");
    }
}
