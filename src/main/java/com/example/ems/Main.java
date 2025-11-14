package com.example.ems;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Console-based menu for EMS. Minimal dependencies; easy to run.
 */
public class Main {
    private static final String DATA_FILE = "data/employees.csv";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        EmployeeRepository repo;
        try {
            repo = new EmployeeRepository(DATA_FILE);
        } catch (IOException e) {
            System.err.println("Failed to initialize data store: " + e.getMessage());
            return;
        }

        while (true) {
            printMenu();
            System.out.print("Choose option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    addEmployee(scanner, repo);
                    break;
                case "2":
                    viewEmployee(scanner, repo);
                    break;
                case "3":
                    removeEmployee(scanner, repo);
                    break;
                case "4":
                    updateEmployee(scanner, repo);
                    break;
                case "5":
                    listAll(repo);
                    break;
                case "6":
                    System.out.println("Exiting. Thank you!");
                    return;
                default:
                    System.out.println("Invalid choice. Enter 1-6.");
            }
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }

    private static void printMenu() {
        System.out.println("\n=== EMPLOYEE MANAGEMENT SYSTEM ===");
        System.out.println("1. Add Employee");
        System.out.println("2. View Employee by ID");
        System.out.println("3. Remove Employee by ID");
        System.out.println("4. Update Employee");
        System.out.println("5. List All Employees");
        System.out.println("6. Exit");
    }

    private static void addEmployee(Scanner scanner, EmployeeRepository repo) {
        try {
            Employee e = readEmployeeInput(scanner, true);
            boolean added = repo.add(e);
            if (added) System.out.println("Employee added successfully.");
            else System.out.println("Employee with ID already exists.");
        } catch (Exception ex) {
            System.out.println("Error adding employee: " + ex.getMessage());
        }
    }

    private static void viewEmployee(Scanner scanner, EmployeeRepository repo) {
        System.out.print("Enter Employee ID: ");
        String id = scanner.nextLine().trim();
        try {
            Optional<Employee> emp = repo.findById(id);
            emp.ifPresentOrElse(
                    System.out::println,
                    () -> System.out.println("Employee not found."));
        } catch (IOException ex) {
            System.out.println("Error reading data: " + ex.getMessage());
        }
    }

    private static void removeEmployee(Scanner scanner, EmployeeRepository repo) {
        System.out.print("Enter Employee ID to remove: ");
        String id = scanner.nextLine().trim();
        try {
            boolean removed = repo.remove(id);
            System.out.println(removed ? "Removed successfully." : "Employee not found.");
        } catch (IOException ex) {
            System.out.println("Error removing: " + ex.getMessage());
        }
    }

    private static void updateEmployee(Scanner scanner, EmployeeRepository repo) {
        System.out.print("Enter Employee ID to update: ");
        String id = scanner.nextLine().trim();
        try {
            Optional<Employee> maybe = repo.findById(id);
            if (maybe.isEmpty()) {
                System.out.println("Employee not found.");
                return;
            }
            System.out.println("Current: " + maybe.get());
            Employee updated = readEmployeeInput(scanner, false);
            // ensure ID remains same
            updated.setId(id);
            boolean ok = repo.update(id, updated);
            System.out.println(ok ? "Updated successfully." : "Update failed.");
        } catch (IOException ex) {
            System.out.println("Error updating: " + ex.getMessage());
        }
    }

    private static void listAll(EmployeeRepository repo) {
        try {
            List<Employee> all = repo.findAll();
            if (all.isEmpty()) {
                System.out.println("No employees found.");
            } else {
                System.out.println("--- Employees ---");
                all.forEach(System.out::println);
            }
        } catch (IOException ex) {
            System.out.println("Error listing: " + ex.getMessage());
        }
    }

    private static Employee readEmployeeInput(Scanner scanner, boolean requireId) {
        Employee e = new Employee();
        if (requireId) {
            System.out.print("ID: ");
            e.setId(scanner.nextLine().trim());
        }
        System.out.print("Name: ");
        e.setName(scanner.nextLine().trim());
        System.out.print("Father's Name: ");
        e.setFatherName(scanner.nextLine().trim());
        System.out.print("Email: ");
        e.setEmail(scanner.nextLine().trim());
        System.out.print("Position: ");
        e.setPosition(scanner.nextLine().trim());
        System.out.print("Contact: ");
        e.setContact(scanner.nextLine().trim());
        System.out.print("Salary: ");
        String sal = scanner.nextLine().trim();
        try {
            e.setSalary(Double.parseDouble(sal));
        } catch (NumberFormatException ex) {
            e.setSalary(0.0);
        }
        return e;
    }
}
