package org.example;

public class SalaryIssue {

    public enum Type {
        UNDERPAID,
        OVERPAID
    }

    private final Employee manager;
    private final Type type;
    private final double difference;

    public SalaryIssue(Employee manager, Type type, double difference) {
        this.manager = manager;
        this.type = type;
        this.difference = difference;
    }

    public Employee getManager() {
        return manager;
    }

    public Type getType() {
        return type;
    }

    public double getDifference() {
        return difference;
    }

    @Override
    public String toString() {
        String direction = type == Type.UNDERPAID ? "less" : "more";
        return String.format("Manager %-25s earns %s than they should by %.2f",
                manager.getFullName() + " (id=" + manager.getId() + ")",
                direction,
                difference);
    }
}

