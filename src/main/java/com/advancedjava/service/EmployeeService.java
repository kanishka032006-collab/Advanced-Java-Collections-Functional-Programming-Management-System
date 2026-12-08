package com.advancedjava.service;

import com.advancedjava.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for managing Employee business operations, providing
 * preloaded sample datasets, and thread-safe attendance logging utilities.
 */
public class EmployeeService {
    private final List<Employee> employees = new ArrayList<>();

    public EmployeeService() {
        initSampleData();
    }

    private void initSampleData() {
        employees.clear();
        employees.add(new Employee("E101", "Priya Sharma", "Software Engineering", 125000.0, "Present"));
        employees.add(new Employee("E102", "Rajesh Kumar", "DevOps", 110000.0, "Present"));
        employees.add(new Employee("E103", "Neha Kapoor", "Human Resources", 72000.0, "Present"));
        employees.add(new Employee("E104", "Amitabh Bachchan", "Finance", 145000.0, "On Leave"));
        employees.add(new Employee("E105", "Tanvi Desai", "Data Science", 135000.0, "Present"));
        employees.add(new Employee("E106", "Siddharth Jain", "Software Engineering", 98000.0, "Absent"));
        employees.add(new Employee("E107", "Sunita Rao", "Finance", 85000.0, "Present"));
        employees.add(new Employee("E108", "Karan Malhotra", "DevOps", 105000.0, "Present"));
        employees.add(new Employee("E109", "Divya Menon", "Data Science", 160000.0, "Present"));
        employees.add(new Employee("E110", "Manish Tiwari", "Human Resources", 68000.0, "Present"));
        employees.add(new Employee("E111", "Deepika Padukone", "Software Engineering", 175000.0, "Present"));
        employees.add(new Employee("E112", "Arjun Rampal", "Finance", 92000.0, "Absent"));
    }

    /**
     * Preloads at least 10 realistic, diverse employee records.
     */
    public void loadSampleData() {
        initSampleData();
    }

    public static List<Employee> createFreshSampleList() {
        EmployeeService temp = new EmployeeService();
        return new ArrayList<>(temp.getAllEmployees());
    }

    public List<Employee> getAllEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public Optional<Employee> getEmployeeById(String id) {
        return employees.stream()
                .filter(e -> e.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    public void addEmployee(Employee employee) {
        if (employee != null) {
            employees.add(employee);
        }
    }

    public boolean recordAttendance(String id) {
        Optional<Employee> empOpt = getEmployeeById(id);
        if (empOpt.isPresent()) {
            empOpt.get().recordAttendance();
            return true;
        }
        return false;
    }

    public List<Employee> filterBySalary(double minSalary) {
        return employees.stream()
                .filter(e -> e.getSalary() >= minSalary)
                .collect(Collectors.toList());
    }

    public double calculateTotalPayroll() {
        return employees.stream()
                .mapToDouble(Employee::getSalary)
                .sum();
    }

    public double calculateAverageSalary() {
        return employees.stream()
                .mapToDouble(Employee::getSalary)
                .average()
                .orElse(0.0);
    }

    public Map<String, List<Employee>> groupByDepartment() {
        return employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment));
    }

    public void printAllEmployees() {
        System.out.println("----------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-18s | %-22s | %-14s | %-10s | %-5s%n",
                "ID", "Employee Name", "Department", "Salary", "Status", "Days");
        System.out.println("----------------------------------------------------------------------------------------------------------------");
        for (Employee e : employees) {
            System.out.printf("%-6s | %-18s | %-22s | $%,12.2f | %-10s | %4d%n",
                    e.getId(), e.getName(), e.getDepartment(), e.getSalary(), e.getAttendanceStatus(), e.getAttendanceDays());
        }
        System.out.println("----------------------------------------------------------------------------------------------------------------");
    }
}
