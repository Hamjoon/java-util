package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getMemoryInfo_3_SBUTest {

    @Test
    public void testGetMemoryInfo() {
        // Arrange – obtain the Runtime instance that SystemUtilities uses internally
        Runtime runtime = Runtime.getRuntime();

        // Act – retrieve the MemoryInfo from the utility class
        SystemUtilities.MemoryInfo memoryInfo = SystemUtilities.getMemoryInfo();

        // Assert – the values must match the Runtime values
        assertEquals("Total memory should match Runtime.totalMemory()", runtime.totalMemory(), memoryInfo.getTotalMemory());
        assertEquals("Free memory should match Runtime.freeMemory()", runtime.freeMemory(), memoryInfo.getFreeMemory());
        assertEquals("Max memory should match Runtime.maxMemory()", runtime.maxMemory(), memoryInfo.getMaxMemory());

        // Additional sanity checks – values should be non‑negative
        assertTrue("Total memory should be non‑negative", memoryInfo.getTotalMemory() >= 0);
        assertTrue("Free memory should be non‑negative", memoryInfo.getFreeMemory() >= 0);
        assertTrue("Max memory should be non‑negative", memoryInfo.getMaxMemory() >= 0);
    }
}
