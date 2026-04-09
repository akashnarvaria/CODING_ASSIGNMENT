package org.example;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class OrgAnalyzerTest {

    private OrgAnalyzer analyzer;

    @Before
    public void setUp() {
        analyzer = new OrgAnalyzer();
    }

    private Employee ceo(int id, double salary) {
        return new Employee(id, "CEO", "Boss", salary, null);
    }

    private Employee emp(int id, double salary, int managerId) {
        return new Employee(id, "Emp" + id, "Last" + id, salary, managerId);
    }

    @Test
    public void noSalaryIssues_whenManagerPaysWithinRange() {
        Employee manager = emp(1, 65_000, 0);
        Employee ceo     = ceo(0, 200_000);
        Employee sub1    = emp(2, 50_000, 1);
        Employee sub2    = emp(3, 50_000, 1);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, manager, sub1, sub2));
        assertTrue(issues.isEmpty());
    }

    @Test
    public void underpaidIssue_whenManagerBelowMinimum() {
        // avg = 50000 -> min = 60000; manager earns 55000 -> shortfall = 5000
        Employee manager = emp(1, 55_000, 0);
        Employee ceo     = ceo(0, 200_000);
        Employee sub1    = emp(2, 50_000, 1);
        Employee sub2    = emp(3, 50_000, 1);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, manager, sub1, sub2));
        assertEquals(1, issues.size());
        assertEquals(SalaryIssue.Type.UNDERPAID, issues.get(0).getType());
        assertEquals(1, issues.get(0).getManager().getId());
        assertEquals(5_000.0, issues.get(0).getDifference(), 0.01);
    }

    @Test
    public void overpaidIssue_whenManagerAboveMaximum() {
        // avg = 50000 -> max = 75000; manager earns 80000 -> excess = 5000
        Employee manager = emp(1, 80_000, 0);
        Employee ceo     = ceo(0, 200_000);
        Employee sub1    = emp(2, 50_000, 1);
        Employee sub2    = emp(3, 50_000, 1);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, manager, sub1, sub2));
        assertEquals(1, issues.size());
        assertEquals(SalaryIssue.Type.OVERPAID, issues.get(0).getType());
        assertEquals(1, issues.get(0).getManager().getId());
        assertEquals(5_000.0, issues.get(0).getDifference(), 0.01);
    }

    @Test
    public void exactlyAtMinBoundary_isNotAnIssue() {
        Employee manager = emp(1, 60_000, 0);
        Employee ceo     = ceo(0, 200_000);
        Employee sub     = emp(2, 50_000, 1);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, manager, sub));
        assertTrue(issues.isEmpty());
    }

    @Test
    public void exactlyAtMaxBoundary_isNotAnIssue() {
        Employee manager = emp(1, 75_000, 0);
        Employee ceo     = ceo(0, 200_000);
        Employee sub     = emp(2, 50_000, 1);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, manager, sub));
        assertTrue(issues.isEmpty());
    }

    @Test
    public void multipleManagers_eachCheckedIndependently() {
        Employee ceo  = ceo(0, 200_000);
        Employee mgr1 = emp(1, 45_000, 0);
        Employee sub1 = emp(3, 40_000, 1);
        Employee mgr2 = emp(2, 50_000, 0);
        Employee sub2 = emp(4, 40_000, 2);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, mgr1, mgr2, sub1, sub2));
        assertEquals(1, issues.size());
        assertEquals(SalaryIssue.Type.UNDERPAID, issues.get(0).getType());
        assertEquals(1, issues.get(0).getManager().getId());
    }

    @Test
    public void employeeWithNoSubordinates_isNotCheckedForSalary() {
        Employee ceo  = ceo(0, 200_000);
        Employee leaf = emp(1, 10_000, 0);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, leaf));
        assertTrue(issues.isEmpty());
    }

    @Test
    public void noReportingIssue_whenDepthIsExactlyFour() {
        Employee c  = ceo(0, 100_000);
        Employee e1 = emp(1, 90_000, 0);
        Employee e2 = emp(2, 80_000, 1);
        Employee e3 = emp(3, 70_000, 2);
        Employee e4 = emp(4, 60_000, 3);
        List<ReportingLineIssue> issues = analyzer.findReportingLineIssues(List.of(c, e1, e2, e3, e4));
        assertTrue(issues.isEmpty());
    }

    @Test
    public void reportingIssue_whenDepthIsFive() {
        Employee c  = ceo(0, 100_000);
        Employee e1 = emp(1, 90_000, 0);
        Employee e2 = emp(2, 80_000, 1);
        Employee e3 = emp(3, 70_000, 2);
        Employee e4 = emp(4, 60_000, 3);
        Employee e5 = emp(5, 50_000, 4);
        List<ReportingLineIssue> issues = analyzer.findReportingLineIssues(List.of(c, e1, e2, e3, e4, e5));
        assertEquals(1, issues.size());
        assertEquals(5, issues.get(0).getEmployee().getId());
        assertEquals(1, issues.get(0).getExcess());
    }

    @Test
    public void reportingIssue_excessReflectsHowFarOverLimit() {
        Employee c  = ceo(0, 100_000);
        Employee e1 = emp(1, 90_000, 0);
        Employee e2 = emp(2, 80_000, 1);
        Employee e3 = emp(3, 70_000, 2);
        Employee e4 = emp(4, 60_000, 3);
        Employee e5 = emp(5, 50_000, 4);
        Employee e6 = emp(6, 40_000, 5);
        Employee e7 = emp(7, 30_000, 6);
        List<ReportingLineIssue> issues = analyzer.findReportingLineIssues(List.of(c, e1, e2, e3, e4, e5, e6, e7));
        Map<Integer, ReportingLineIssue> byId = issues.stream()
                .collect(Collectors.toMap(i -> i.getEmployee().getId(), Function.identity()));
        assertFalse(byId.containsKey(4));
        assertTrue(byId.containsKey(5));
        assertEquals(1, byId.get(5).getExcess());
        assertTrue(byId.containsKey(6));
        assertEquals(2, byId.get(6).getExcess());
        assertTrue(byId.containsKey(7));
        assertEquals(3, byId.get(7).getExcess());
    }

    @Test
    public void ceo_hasNoReportingIssue() {
        Employee c = ceo(0, 100_000);
        List<ReportingLineIssue> issues = analyzer.findReportingLineIssues(List.of(c));
        assertTrue(issues.isEmpty());
    }

    @Test
    public void directReportOfCeo_hasNoReportingIssue() {
        Employee c  = ceo(0, 100_000);
        Employee e1 = emp(1, 50_000, 0);
        List<ReportingLineIssue> issues = analyzer.findReportingLineIssues(List.of(c, e1));
        assertTrue(issues.isEmpty());
    }

    @Test
    public void computeDepth_directReportOfCeoIsOne() {
        Employee ceo  = ceo(0, 100_000);
        Employee emp1 = emp(1, 50_000, 0);
        Map<Integer, Employee> byId = Map.of(0, ceo, 1, emp1);
        assertEquals(1, analyzer.computeDepth(emp1, byId));
    }

    @Test
    public void computeDepth_ceoIsZero() {
        Employee ceo = ceo(0, 100_000);
        Map<Integer, Employee> byId = Map.of(0, ceo);
        assertEquals(0, analyzer.computeDepth(ceo, byId));
    }

    @Test
    public void computeDepth_missingManagerReturnsMinusOne() {
        Employee emp1 = emp(1, 50_000, 99);
        Map<Integer, Employee> byId = Map.of(1, emp1);
        assertEquals(-1, analyzer.computeDepth(emp1, byId));
    }

    // --- Empty list ---

    @Test
    public void emptyList_salaryIssues_returnsEmpty() {
        assertTrue(analyzer.findSalaryIssues(List.of()).isEmpty());
    }

    @Test
    public void emptyList_reportingLineIssues_returnsEmpty() {
        assertTrue(analyzer.findReportingLineIssues(List.of()).isEmpty());
    }

    // --- CEO salary ---

    @Test
    public void ceo_isNeverFlaggedForSalaryIssue() {
        // CEO has no manager, so should never appear in salary issues
        Employee c = ceo(0, 10);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(c));
        assertTrue(issues.isEmpty());
    }

    // --- Single subordinate ---

    @Test
    public void managerWithOneSubordinate_underpaid() {
        // avg = 50000 -> min = 60000; manager earns 55000 -> shortfall = 5000
        Employee ceo     = ceo(0, 200_000);
        Employee manager = emp(1, 55_000, 0);
        Employee sub     = emp(2, 50_000, 1);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, manager, sub));
        assertEquals(1, issues.size());
        assertEquals(SalaryIssue.Type.UNDERPAID, issues.get(0).getType());
        assertEquals(5_000.0, issues.get(0).getDifference(), 0.01);
    }

    @Test
    public void managerWithOneSubordinate_overpaid() {
        // avg = 50000 -> max = 75000; manager earns 80000 -> excess = 5000
        Employee ceo     = ceo(0, 200_000);
        Employee manager = emp(1, 80_000, 0);
        Employee sub     = emp(2, 50_000, 1);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, manager, sub));
        assertEquals(1, issues.size());
        assertEquals(SalaryIssue.Type.OVERPAID, issues.get(0).getType());
        assertEquals(5_000.0, issues.get(0).getDifference(), 0.01);
    }

    // --- Multiple issues at once ---

    @Test
    public void multipleManagers_bothUnderpaidAndOverpaid() {
        Employee ceo  = ceo(0, 200_000);
        // mgr1: avg=50000, min=60000, earns 55000 -> UNDERPAID by 5000
        Employee mgr1 = emp(1, 55_000, 0);
        Employee sub1 = emp(3, 50_000, 1);
        // mgr2: avg=50000, max=75000, earns 80000 -> OVERPAID by 5000
        Employee mgr2 = emp(2, 80_000, 0);
        Employee sub2 = emp(4, 50_000, 2);
        List<SalaryIssue> issues = analyzer.findSalaryIssues(List.of(ceo, mgr1, mgr2, sub1, sub2));
        assertEquals(2, issues.size());
        long underpaidCount = issues.stream().filter(i -> i.getType() == SalaryIssue.Type.UNDERPAID).count();
        long overpaidCount  = issues.stream().filter(i -> i.getType() == SalaryIssue.Type.OVERPAID).count();
        assertEquals(1, underpaidCount);
        assertEquals(1, overpaidCount);
    }

    // --- toString ---

    @Test
    public void salaryIssue_toString_underpaid_containsKeyInfo() {
        Employee manager = emp(1, 55_000, 0);
        SalaryIssue issue = new SalaryIssue(manager, SalaryIssue.Type.UNDERPAID, 5_000.0);
        String s = issue.toString();
        assertTrue(s.contains("Emp1"));
        assertTrue(s.contains("less"));
        assertTrue(s.contains("5000.00"));
    }

    @Test
    public void salaryIssue_toString_overpaid_containsKeyInfo() {
        Employee manager = emp(1, 80_000, 0);
        SalaryIssue issue = new SalaryIssue(manager, SalaryIssue.Type.OVERPAID, 5_000.0);
        String s = issue.toString();
        assertTrue(s.contains("Emp1"));
        assertTrue(s.contains("more"));
        assertTrue(s.contains("5000.00"));
    }

    @Test
    public void reportingLineIssue_toString_containsKeyInfo() {
        Employee e = emp(5, 50_000, 4);
        ReportingLineIssue issue = new ReportingLineIssue(e, 2);
        String s = issue.toString();
        assertTrue(s.contains("Emp5"));
        assertTrue(s.contains("2"));
    }

    // --- Employee.getFullName ---

    @Test
    public void employee_getFullName_concatenatesFirstAndLast() {
        Employee e = new Employee(1, "John", "Doe", 50_000, null);
        assertEquals("John Doe", e.getFullName());
    }
}
