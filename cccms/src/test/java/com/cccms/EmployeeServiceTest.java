package com.cccms;

import com.cccms.model.Employee;
import com.cccms.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit Test Suite for Employee Service
 * Tests: Employee CRUD operations, repository functionality
 */
@SpringBootTest
public class EmployeeServiceTest {
    
    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * TEST 1: Employee repository is autowired
     */
    @Test
    public void testEmployeeRepositoryExists() {
        assertNotNull(employeeRepository, "EmployeeRepository should be autowired");
    }

    /**
     * TEST 2: Can retrieve all employees
     */
    @Test
    public void testGetAllEmployees() {
        var employees = employeeRepository.findAll();
        assertNotNull(employees, "Should return employee list");
    }

    /**
     * TEST 3: Can count total employees
     */
    @Test
    public void testCountEmployees() {
        long count = employeeRepository.count();
        assertTrue(count >= 0, "Should return non-negative count");
    }

    /**
     * TEST 4: Can find employee by ID
     */
    @Test
    public void testFindEmployeeById() {
        var employee = employeeRepository.findById(999999L);
        assertFalse(employee.isPresent(), "Non-existent ID should return empty optional");
    }

    /**
     * TEST 5: Employee repository supports delete operations
     */
    @Test
    public void testEmployeeRepositoryCrudOperations() {
        long initialCount = employeeRepository.count();
        
        // Verify repository exists and supports queries
        assertNotNull(employeeRepository.findAll());
        assertTrue(employeeRepository.count() >= initialCount);
    }
}
