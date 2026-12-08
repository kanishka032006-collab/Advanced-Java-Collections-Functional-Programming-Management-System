package com.advancedjava.model;

import java.util.Objects;

/**
 * Model class representing an Employee in the Management System.
 * Demonstrates encapsulation, thread-safe attendance tracking, and domain logic.
 */
public class Employee {
    private String id;
    private String name;
    private String department;
    private double salary;
    private String attendanceStatus;
    private int attendanceDays;

    public Employee(String id, String name, String department, double salary, String attendanceStatus) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
        this.attendanceStatus = attendanceStatus;
        this.attendanceDays = "Present".equalsIgnoreCase(attendanceStatus) ? 1 : 0;
    }

    public Employee(String id, String name, String department, double salary) {
        this(id, name, department, salary, "Present");
    }

    /**
     * Default constructor for Constructor Reference demonstration
     */
    public Employee() {
        this("E000", "Default Employee", "General", 50000.0, "Present");
    }

    // Static helper for Method Reference demonstration
    public static boolean isHighEarner(Employee e) {
        return e != null && e.getSalary() >= 100000.0;
    }

    // Instance helper for Method Reference demonstration
    public boolean isEligibleForBonus() {
        return this.salary < 120000.0 && "Present".equalsIgnoreCase(this.attendanceStatus);
    }

    public synchronized void recordAttendance() {
        this.attendanceDays++;
        this.attendanceStatus = "Present";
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

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public String getAttendanceStatus() {
        return attendanceStatus;
    }

    public void setAttendanceStatus(String attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }

    public int getAttendanceDays() {
        return attendanceDays;
    }

    public void setAttendanceDays(int attendanceDays) {
        this.attendanceDays = attendanceDays;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return Objects.equals(id, employee.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Employee[ID: %-5s | Name: %-16s | Dept: %-18s | Salary: $%,10.2f | Status: %-8s | Days: %2d]",
                id, name, department, salary, attendanceStatus, attendanceDays);
    }
}
