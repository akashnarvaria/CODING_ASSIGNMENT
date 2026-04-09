package org.example;

public class ReportingLineIssue {

    private final Employee employee;
    private final int excess;

    public ReportingLineIssue(Employee employee, int excess) {
        this.employee = employee;
        this.excess = excess;
    }

    public Employee getEmployee() {
        return employee;
    }

    public int getExcess() {
        return excess;
    }

    @Override
    public String toString() {
        return String.format("Employee %-25s has a reporting line that is too long by %d level(s)",
                employee.getFullName() + " (id=" + employee.getId() + ")",
                excess);
    }
}

