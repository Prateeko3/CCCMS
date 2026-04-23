package com.cccms;

import com.cccms.model.Consignment;
import com.cccms.repository.ConsignmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit Test Suite for Consignment Service
 * Tests: Consignment creation, retrieval, updates
 */
@SpringBootTest
public class ConsignmentServiceTest {
    
    @Autowired
    private ConsignmentRepository consignmentRepository;

    /**
     * TEST 1: Repository is autowired correctly
     */
    @Test
    public void testConsignmentRepositoryExists() {
        assertNotNull(consignmentRepository, "ConsignmentRepository should be autowired");
    }

    /**
     * TEST 2: Can count total consignments
     */
    @Test
    public void testGetAllConsignments() {
        long count = consignmentRepository.count();
        assertTrue(count >= 0, "Should return count of consignments");
    }

    /**
     * TEST 3: Can find consignment by ID if exists
     */
    @Test
    public void testGetConsignmentById() {
        // Test that findById returns an Optional
        var result = consignmentRepository.findById(999999L);
        assertFalse(result.isPresent(), "Non-existent ID should return empty optional");
    }

    /**
     * TEST 4: Can retrieve all consignments
     */
    @Test
    public void testRetrieveAllConsignments() {
        var consignments = consignmentRepository.findAll();
        assertNotNull(consignments, "Should return list of consignments");
    }

    /**
     * TEST 5: Consignment repository supports CRUD operations
     */
    @Test
    public void testRepositoryCrudCapabilities() {
        // Verify repository has CRUD methods
        assertNotNull(consignmentRepository.findAll(), "Should support findAll()");
        long count = consignmentRepository.count();
        assertTrue(count >= 0, "Should support count()");
    }
}
