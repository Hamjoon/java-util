package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SystemUtilities_getMemoryInfo_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for this test class
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialization required
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void testGetMemoryInfoReturnsValidData() {
        // Act
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();

        // Assert basic sanity checks
        assertNotNull(info, "MemoryInfo should never be null");
        assertTrue(info.getTotalMemory() > 0, "Total memory must be greater than 0");
        assertTrue(info.getFreeMemory() >= 0, "Free memory must be non‑negative");
        assertTrue(info.getMaxMemory() > 0, "Max memory must be greater than 0");

        // Logical relationships between the values
        assertTrue(info.getFreeMemory() <= info.getTotalMemory(),
                "Free memory cannot exceed total memory");
        assertTrue(info.getTotalMemory() <= info.getMaxMemory(),
                "Total memory cannot exceed max memory");
    }

    @Test
    void testGetMemoryInfoCreatesNewInstanceEachCall() {
        // Act
        SystemUtilities.MemoryInfo first = SystemUtilities.getMemoryInfo();
        SystemUtilities.MemoryInfo second = SystemUtilities.getMemoryInfo();

        // Assert that the two calls return distinct objects (no caching)
        assertNotSame(first, second, "Each call should return a new MemoryInfo instance");

        // The values may be identical but the objects must be different
        assertEquals(first.getTotalMemory(), second.getTotalMemory(),
                "Total memory values should be equal for successive calls");
        assertEquals(first.getFreeMemory(), second.getFreeMemory(),
                "Free memory values should be equal for successive calls");
        assertEquals(first.getMaxMemory(), second.getMaxMemory(),
                "Max memory values should be equal for successive calls");
    }

    @Test
    void testMemoryInfoConstructorAndAccessors() {
        // Arrange
        long total = 1234L;
        long free = 567L;
        long max = 4321L;

        // Act
        SystemUtilities.MemoryInfo info = new SystemUtilities.MemoryInfo(total, free, max);

        // Assert
        assertEquals(total, info.getTotalMemory(), "Total memory accessor should return the value passed to the constructor");
        assertEquals(free, info.getFreeMemory(), "Free memory accessor should return the value passed to the constructor");
        assertEquals(max, info.getMaxMemory(), "Max memory accessor should return the value passed to the constructor");
    }
}