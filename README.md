# Code Exercise 106 — BIG COMPANY Org Analyzer

## Problem Statement

BIG COMPANY employs a lot of employees. The company would like to analyze its organizational
structure and identify potential improvements.

- Every **manager** must earn **at least 20% more** than the average salary of their direct subordinates,
  but **no more than 50% more** than that average.
- Employees with **more than 4 managers** between them and the CEO have a reporting line that is too long.

The program reads a CSV file of employees and reports:
- Which managers earn **less** than they should, and by how much
- Which managers earn **more** than they should, and by how much
- Which employees have a **reporting line that is too long**, and by how much

---

## CSV File Format

```
Id,firstName,lastName,salary,managerId
123,Joe,Doe,60000,
124,Martin,Chekov,45000,123
125,Bob,Ronstad,47000,123
```

- Each line represents one employee (CEO included)
- The CEO has no `managerId` (left empty)
- Up to 1000 rows supported

---

## Tech Stack

- **Java SE 17**
- **JUnit 4** for tests
- **Maven** for build

---

## How to Build

```bash
mvn package -DskipTests
```

---

## How to Run

### Using the default `employees.csv` in the current directory:
```bash
java -jar target/parsefile-1.0-SNAPSHOT.jar
```

### Using a custom external file path:
```bash
java -jar target/parsefile-1.0-SNAPSHOT.jar /path/to/your/file.csv
```

### Example with the provided sample file:
```bash
java -jar target/parsefile-1.0-SNAPSHOT.jar employees.csv
```

---

## How to Run Tests

```bash
mvn test
```

---

## Sample Output

```
=== Managers earning LESS than they should (1) ===
  Manager Joe Doe (id=123)              earns less than they should by 3000.00

=== Managers earning MORE than they should (0) ===
  None.

=== Employees with reporting line TOO LONG (1) ===
  Employee Bob Smith (id=301)           has a reporting line that is too long by 1 level(s)
```
