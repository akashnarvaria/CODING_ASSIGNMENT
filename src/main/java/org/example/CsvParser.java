package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CsvParser {

    private static final int EXPECTED_COLUMNS = 5;
    
    public List<Employee> parse(String filePath) throws IOException {
        List<Employee> employees = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;

            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue; // skip header row
                }

                line = line.trim();
                if (line.isEmpty()) {
                    continue; // skip blank lines
                }

                Employee employee = parseLine(line);
                if (employee != null) {
                    employees.add(employee);
                }
            }
        }

        return employees;
    }
    
    Employee parseLine(String line) {
        String[] parts = line.split(",", -1);

        if (parts.length < EXPECTED_COLUMNS) {
            System.err.println("WARNING: Skipping malformed line (expected " + EXPECTED_COLUMNS
                    + " columns): " + line);
            return null;
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            String firstName = parts[1].trim();
            String lastName = parts[2].trim();
            double salary = Double.parseDouble(parts[3].trim());
            if (salary <= 0) {
                System.err.println("WARNING: Skipping line with non-positive salary: " + line);
                return null;
            }
            String managerRaw = parts[4].trim();
            Integer managerId = managerRaw.isEmpty() ? null : Integer.parseInt(managerRaw);

            return new Employee(id, firstName, lastName, salary, managerId);

        } catch (NumberFormatException e) {
            System.err.println("WARNING: Skipping line with invalid numeric value: " + line);
            return null;
        }
    }
}
