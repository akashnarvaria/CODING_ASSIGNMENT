package org.example;

import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.*;

public class CsvParserTest {

    private CsvParser parser;
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        parser = new CsvParser();
        tempFile = File.createTempFile("employees_test", ".csv");
        tempFile.deleteOnExit();
    }

    @Test
    public void parseLine_validLineWithManager_returnsEmployee() {
        Employee e = parser.parseLine("124,Martin,Chekov,45000,123");
        assertNotNull(e);
        assertEquals(124, e.getId());
        assertEquals("Martin", e.getFirstName());
        assertEquals("Chekov", e.getLastName());
        assertEquals(45000.0, e.getSalary(), 0.0);
        assertEquals(Integer.valueOf(123), e.getManagerId());
        assertFalse(e.isCeo());
    }

    @Test
    public void parseLine_validLineWithoutManager_returnsCeo() {
        Employee e = parser.parseLine("123,Joe,Doe,60000,");
        assertNotNull(e);
        assertEquals(123, e.getId());
        assertNull(e.getManagerId());
        assertTrue(e.isCeo());
    }

    @Test
    public void parseLine_tooFewColumns_returnsNull() {
        Employee e = parser.parseLine("123,Joe,Doe,60000");
        assertNull(e);
    }

    @Test
    public void parseLine_nonNumericId_returnsNull() {
        Employee e = parser.parseLine("abc,Joe,Doe,60000,");
        assertNull(e);
    }

    @Test
    public void parseLine_nonNumericSalary_returnsNull() {
        Employee e = parser.parseLine("123,Joe,Doe,notANumber,");
        assertNull(e);
    }

    @Test
    public void parseLine_decimalSalary_parsedCorrectly() {
        Employee e = parser.parseLine("123,Joe,Doe,55000.50,");
        assertNotNull(e);
        assertEquals(55000.50, e.getSalary(), 0.0);
    }

    @Test
    public void parse_headerIsSkipped() throws IOException {
        Files.write(tempFile.toPath(),
                "Id,firstName,lastName,salary,managerId\n1,Alice,Smith,50000,\n".getBytes());
        List<Employee> result = parser.parse(tempFile.getPath());
        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getFirstName());
    }

    @Test
    public void parse_blankLinesAreSkipped() throws IOException {
        Files.write(tempFile.toPath(),
                "Id,firstName,lastName,salary,managerId\n1,Alice,Smith,50000,\n\n2,Bob,Jones,40000,1\n".getBytes());
        List<Employee> result = parser.parse(tempFile.getPath());
        assertEquals(2, result.size());
    }

    @Test
    public void parse_malformedLineIsSkipped() throws IOException {
        Files.write(tempFile.toPath(),
                "Id,firstName,lastName,salary,managerId\n1,Alice,Smith,50000,\nBADLINE\n2,Bob,Jones,40000,1\n".getBytes());
        List<Employee> result = parser.parse(tempFile.getPath());
        assertEquals(2, result.size());
    }

    @Test
    public void parse_emptyFileReturnsEmptyList() throws IOException {
        Files.write(tempFile.toPath(),
                "Id,firstName,lastName,salary,managerId\n".getBytes());
        List<Employee> result = parser.parse(tempFile.getPath());
        assertTrue(result.isEmpty());
    }

    @Test(expected = IOException.class)
    public void parse_nonExistentFileThrowsIOException() throws IOException {
        parser.parse("/does/not/exist.csv");
    }

    // --- Edge cases ---

    @Test
    public void parseLine_whitespaceTrimmed_returnsEmployee() {
        Employee e = parser.parseLine(" 124 , Martin , Chekov , 45000 , 123 ");
        assertNotNull(e);
        assertEquals(124, e.getId());
        assertEquals("Martin", e.getFirstName());
        assertEquals("Chekov", e.getLastName());
        assertEquals(45000.0, e.getSalary(), 0.0);
        assertEquals(Integer.valueOf(123), e.getManagerId());
    }

    @Test
    public void parseLine_negativeSalary_returnsNull() {
        Employee e = parser.parseLine("123,Joe,Doe,-1000,");
        assertNull(e);
    }

    @Test
    public void parseLine_zeroSalary_returnsNull() {
        Employee e = parser.parseLine("123,Joe,Doe,0,");
        assertNull(e);
    }

    @Test
    public void parseLine_nonIntegerManagerId_returnsNull() {
        Employee e = parser.parseLine("123,Joe,Doe,50000,abc");
        assertNull(e);
    }
}
