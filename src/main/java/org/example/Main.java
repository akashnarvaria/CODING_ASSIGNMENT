package org.example;

import java.io.IOException;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        String filePath = args.length > 0 ? args[0] : "employees.csv";

        CsvParser parser = new CsvParser();
        List<Employee> employees;

        try {
            employees = parser.parse(filePath);
        } catch (IOException e) {
            System.err.println("ERROR: Could not read file '" + filePath + "': " + e.getMessage());
            System.exit(1);
            return;
        }

        if (employees.isEmpty()) {
            System.out.println("No employee records found in: " + filePath);
            return;
        }

        OrgAnalyzer analyzer = new OrgAnalyzer();

        // Salary analysis
        List<SalaryIssue> salaryIssues = analyzer.findSalaryIssues(employees);

        List<SalaryIssue> underpaid = salaryIssues.stream()
                .filter(i -> i.getType() == SalaryIssue.Type.UNDERPAID)
                .toList();

        List<SalaryIssue> overpaid = salaryIssues.stream()
                .filter(i -> i.getType() == SalaryIssue.Type.OVERPAID)
                .toList();

        System.out.println("=== Managers earning LESS than they should (" + underpaid.size() + ") ===");
        if (underpaid.isEmpty()) {
            System.out.println("  None.");
        } else {
            underpaid.forEach(i -> System.out.println("  " + i));
        }
        System.out.println();

        System.out.println("=== Managers earning MORE than they should (" + overpaid.size() + ") ===");
        if (overpaid.isEmpty()) {
            System.out.println("  None.");
        } else {
            overpaid.forEach(i -> System.out.println("  " + i));
        }
        System.out.println();

        // Reporting-line analysis
        List<ReportingLineIssue> reportingIssues = analyzer.findReportingLineIssues(employees);

        System.out.println("=== Employees with reporting line TOO LONG (" + reportingIssues.size() + ") ===");
        if (reportingIssues.isEmpty()) {
            System.out.println("  None.");
        } else {
            reportingIssues.forEach(i -> System.out.println("  " + i));
        }
        System.out.println();
    }
}

