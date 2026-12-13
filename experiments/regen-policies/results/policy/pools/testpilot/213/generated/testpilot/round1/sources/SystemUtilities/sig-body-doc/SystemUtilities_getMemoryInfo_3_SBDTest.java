package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getMemoryInfo_3_SBDTest {

    @Test
    public void testGetMemoryInfo() {
        // Arrange – obtain the current Runtime values directly
        Runtime runtime = Runtime.getRuntime();
        long expectedTotal = runtime.totalMemory();
        long expectedFree  = runtime.freeMemory();
        long expectedMax   = runtime.maxMemory();

        // Act – call the method under test
        MemoryInfo info = SystemUtilities.getMemoryInfo();

        // Assert – the MemoryInfo values must match the Runtime values
        assertNotNull("MemoryInfo should not be null", info);
        assertEquals("Total memory should match Runtime.totalMemory()", expectedTotal, info.getTotalMemory());
        assertEquals("Free memory should match Runtime.freeMemory()", expectedFree, info.getFreeMemory());
        assertEquals("Max memory should match Runtime.maxMemory()", expectedMax, info.getMaxMemory());

        // Additional sanity checks
        assertTrue("Free memory cannot exceed total memory", info.getFreeMemory() <= info.getTotalMemory());
        assertTrue("Total memory cannot exceed max memory", info.getTotalMemory() <= info.getMaxMemory());
        assertTrue("All memory values should be non‑negative", 
                info.getTotalMemory() >= 0 && info.getFreeMemory() >= 0 && info.getMaxMemory() >= 0);
    }
}
