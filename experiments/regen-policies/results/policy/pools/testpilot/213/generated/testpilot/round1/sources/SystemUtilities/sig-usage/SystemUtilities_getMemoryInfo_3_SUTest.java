package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getMemoryInfo_3_SUTest {

    @Test
    public void testGetMemoryInfo() {
        // Act
        MemoryInfo memoryInfo = SystemUtilities.getMemoryInfo();

        // Assert that the returned object is not null
        assertNotNull("MemoryInfo should not be null", memoryInfo);

        // Assert that the memory values are sensible (non‑negative and logically consistent)
        long total = memoryInfo.getTotalMemory();
        long free  = memoryInfo.getFreeMemory();
        long max   = memoryInfo.getMaxMemory();

        assertTrue("Total memory should be greater than zero", total > 0);
        assertTrue("Free memory should be non‑negative", free >= 0);
        assertTrue("Max memory should be greater than zero", max > 0);
        assertTrue("Total memory should be at least as large as free memory", total >= free);
        assertTrue("Max memory should be at least as large as total memory", max >= total);
    }
}
