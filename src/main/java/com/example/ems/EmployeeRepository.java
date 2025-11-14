package com.example.ems;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Simple CSV-backed repository. Not thread-safe (OK for demo/interview).
 */
public class EmployeeRepository {
    private final Path filePath;
    private final String header = "id,name,fatherName,email,position,contact,salary";

    public EmployeeRepository(String csvFile) throws IOException {
        this.filePath = Paths.get(csvFile);
        if (Files.notExists(filePath)) {
            Files.createDirectories(filePath.getParent() == null ? Paths.get(".") : filePath.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardOpenOption.CREATE)) {
                bw.write(header);
                bw.newLine();
            }
        }
    }

    public List<Employee> findAll() throws IOException {
        try (BufferedReader br = Files.newBufferedReader(filePath)) {
            return br.lines()
                    .skip(1) // skip header
                    .filter(line -> !line.trim().isEmpty())
                    .map(Employee::fromCsv)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
    }

    public Optional<Employee> findById(String id) throws IOException {
        return findAll().stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    public boolean add(Employee e) throws IOException {
        if (findById(e.getId()).isPresent()) return false;
        try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            bw.write(e.toCsv());
            bw.newLine();
        }
        return true;
    }

    public boolean remove(String id) throws IOException {
        List<Employee> all = findAll();
        boolean removed = all.removeIf(emp -> emp.getId().equals(id));
        if (removed) persist(all);
        return removed;
    }

    public boolean update(String id, Employee updated) throws IOException {
        List<Employee> all = findAll();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(id)) {
                all.set(i, updated);
                found = true;
                break;
            }
        }
        if (found) persist(all);
        return found;
    }

    private void persist(List<Employee> list) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardOpenOption.TRUNCATE_EXISTING)) {
            bw.write(header);
            bw.newLine();
            for (Employee e : list) {
                bw.write(e.toCsv());
                bw.newLine();
            }
        }
    }
}
