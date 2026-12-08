package com.advancedjava.model;

import java.util.Objects;

/**
 * Model class representing a Student in the Management System.
 * Demonstrates encapsulation, object equality, hashing, and domain logic.
 */
public class Student {
    private String id;
    private String name;
    private String department;
    private double marks;
    private String grade;

    public Student(String id, String name, String department, double marks) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.marks = marks;
        this.grade = calculateGrade(marks);
    }

    public Student(String id, String name, String department, double marks, String grade) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.marks = marks;
        this.grade = grade != null ? grade : calculateGrade(marks);
    }

    /**
     * Default constructor for constructor reference demonstration
     */
    public Student() {
        this("S000", "Default Student", "General", 0.0);
    }

    public static String calculateGrade(double marks) {
        if (marks >= 90.0) return "A+";
        if (marks >= 80.0) return "A";
        if (marks >= 70.0) return "B";
        if (marks >= 60.0) return "C";
        if (marks >= 50.0) return "D";
        return "F";
    }

    public boolean isPassed() {
        return this.marks >= 50.0;
    }

    // Static helper for Method Reference demonstration
    public static boolean isTopPerformer(Student s) {
        return s != null && s.getMarks() >= 85.0;
    }

    // Instance helper for Method Reference demonstration
    public boolean hasDistinction() {
        return this.marks >= 75.0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
        this.grade = calculateGrade(marks);
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(id, student.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Student[ID: %-5s | Name: %-16s | Dept: %-18s | Marks: %5.1f | Grade: %-2s | Status: %s]",
                id, name, department, marks, grade, (isPassed() ? "PASS" : "FAIL"));
    }
}
