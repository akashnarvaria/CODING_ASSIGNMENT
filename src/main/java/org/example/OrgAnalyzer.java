package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class OrgAnalyzer {

    private static final double MIN_FACTOR = 1.20;
    private static final double MAX_FACTOR = 1.50;
    private static final int MAX_MANAGERS_ABOVE = 4;
    
    public List<SalaryIssue> findSalaryIssues(List<Employee> employees) {
        Map<Integer, List<Employee>> subordinates = buildSubordinateMap(employees);
        Map<Integer, Employee> employeeById = buildEmployeeMap(employees);

        List<SalaryIssue> issues = new ArrayList<>();

        for (int managerId : subordinates.keySet()) {
            List<Employee> reports = subordinates.get(managerId);

            Employee manager = employeeById.get(managerId);
            if (manager == null) {
                System.err.println("WARNING: Manager with id=" + managerId + " not found in employee list.");
                continue;
            }

            if (manager.isCeo()) {
                continue; // CEO has no manager to compare against
            }

            double averageSubordinateSalary = reports.stream()
                    .mapToDouble(Employee::getSalary)
                    .average()
                    .orElse(0.0);

            double minExpected = averageSubordinateSalary * MIN_FACTOR;
            double maxExpected = averageSubordinateSalary * MAX_FACTOR;

            if (manager.getSalary() < minExpected) {
                double shortfall = minExpected - manager.getSalary();
                issues.add(new SalaryIssue(manager, SalaryIssue.Type.UNDERPAID, shortfall));
            } else if (manager.getSalary() > maxExpected) {
                double excess = manager.getSalary() - maxExpected;
                issues.add(new SalaryIssue(manager, SalaryIssue.Type.OVERPAID, excess));
            }
        }

        return issues;
    }
    
    public List<ReportingLineIssue> findReportingLineIssues(List<Employee> employees) {
        Map<Integer, Employee> employeeById = buildEmployeeMap(employees);

        List<ReportingLineIssue> issues = new ArrayList<>();

        for (Employee employee : employees) {
            if (employee.isCeo()) {
                continue;
            }

            int depth = computeDepth(employee, employeeById);
            // depth = number of managers between the employee and the CEO
            if (depth > MAX_MANAGERS_ABOVE) {
                issues.add(new ReportingLineIssue(employee, depth - MAX_MANAGERS_ABOVE));
            }
        }

        return issues;
    }
    
    int computeDepth(Employee employee, Map<Integer, Employee> employeeById) {
        int depth = 0;
        Employee current = employee;
        int maxIterations = employeeById.size();

        while (!current.isCeo()) {
            Integer managerId = current.getManagerId();
            if (managerId == null) break;

            Employee manager = employeeById.get(managerId);
            if (manager == null || manager.isCeo()) {
                System.err.println("WARNING: Employee " + current.getFullName()
                        + " (id=" + current.getId() + ") references unknown managerId=" + managerId);
                return -1;
            }
            depth++;
            current = manager;

            if (depth > maxIterations) {
                System.err.println("WARNING: Cycle detected in reporting hierarchy for employee "
                        + employee.getFullName() + " (id=" + employee.getId() + ")");
                return -1;
            }
        }

        return depth;
    }

    private Map<Integer, List<Employee>> buildSubordinateMap(List<Employee> employees) {
        return employees.stream()
                .filter(e -> e.getManagerId() != null)
                .collect(Collectors.groupingBy(Employee::getManagerId));
    }

    private Map<Integer, Employee> buildEmployeeMap(List<Employee> employees) {
        return employees.stream()
                .collect(Collectors.toMap(Employee::getId, e -> e));
    }
}
