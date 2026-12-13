package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getMemoryInfo_3_SBDUTest {

    @Test
    public void testGetMemoryInfo() {
        // Arrange – obtain the current Runtime values directly
        Runtime runtime = Runtime.getRuntime();
        long expectedTotal = runtime.totalMemory();
        long expectedFree = runtime.freeMemory();
        long expectedMax = runtime.maxMemory();

        // Act – call the method under test
        SystemUtilities.MemoryInfo memoryInfo = SystemUtilities.getMemoryInfo();

        // Assert – verify that the returned values match the Runtime values
        assertEquals("Total memory should match Runtime.totalMemory()", expectedTotal, memoryInfo.getTotalMemory());
        assertEquals("Free memory should match Runtime.freeMemory()", expectedFree, memoryInfo.getFreeMemory());
        assertEquals("Max memory should match Runtime.maxMemory()", expectedMax, memoryInfo.getMaxMemory());

        // Additional sanity checks
        assertTrue("Total memory should be non‑negative", memoryInfo.getTotalMemory() >= 0);
        assertTrue("Free memory should be non‑negative", memoryInfo.getFreeMemory() >= 0);
        assertTrue("Max memory should be non‑negative", memoryInfo.getMaxMemory() >= 0);
        assertTrue("Total memory should be greater than or equal to free memory", 
                   memoryInfo.getTotalMemory() >= memoryInfo.getFreeMemory());
    }
}
