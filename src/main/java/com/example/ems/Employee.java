package com.example.ems;

import java.util.Objects;

/**
 * Simple POJO representing an Employee.
 */
public class Employee {
    private String id;
    private String name;
    private String fatherName;
    private String email;
    private String position;
    private String contact;
    private double salary;

    public Employee() {}

    public Employee(String id, String name, String fatherName, String email,
                    String position, String contact, double salary) {
        this.id = id;
        this.name = name;
        this.fatherName = fatherName;
        this.email = email;
        this.position = position;
        this.contact = contact;
        this.salary = salary;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    @Override
    public String toString() {
        return String.join(" | ",
                id, name, fatherName, email, position, contact, String.format("%.2f", salary));
    }

    public String toCsv() {
        // Simple CSV escaping for comma (not full-proof; fine for this small project)
        return String.format("%s,%s,%s,%s,%s,%s,%.2f",
                escapeCsv(id), escapeCsv(name), escapeCsv(fatherName),
                escapeCsv(email), escapeCsv(position), escapeCsv(contact), salary);
    }

    public static Employee fromCsv(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length < 7) return null;
        Employee e = new Employee();
        e.setId(unescapeCsv(parts[0]));
        e.setName(unescapeCsv(parts[1]));
        e.setFatherName(unescapeCsv(parts[2]));
        e.setEmail(unescapeCsv(parts[3]));
        e.setPosition(unescapeCsv(parts[4]));
        e.setContact(unescapeCsv(parts[5]));
        try {
            e.setSalary(Double.parseDouble(parts[6]));
        } catch (NumberFormatException ex) {
            e.setSalary(0.0);
        }
        return e;
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        return s.replace(",", "\\,");
    }

    private static String unescapeCsv(String s) {
        if (s == null) return "";
        return s.replace("\\,", ",");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Employee emp = (Employee) o;
        return Objects.equals(id, emp.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
