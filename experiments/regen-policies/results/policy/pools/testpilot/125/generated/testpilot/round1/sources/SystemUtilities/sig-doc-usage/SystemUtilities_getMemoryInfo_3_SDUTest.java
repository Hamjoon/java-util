package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getMemoryInfo_3_SDUTest {

    @Test
    public void testGetMemoryInfo() {
        // Obtain the memory information from the utility class
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();

        // The returned object must not be null
        assertNotNull("MemoryInfo should not be null", info);

        // Total memory reported by the JVM should be a positive number
        long total = info.getTotalMemory();
        assertTrue("Total memory should be > 0", total > 0);

        // Free memory should be non‑negative and not exceed total memory
        long free = info.getFreeMemory();
        assertTrue("Free memory should be >= 0", free >= 0);
        assertTrue("Free memory should not exceed total memory", free <= total);

        // Max memory may be undefined (value -1) or a positive number.
        // If defined, it must be at least as large as total memory.
        long max = info.getMaxMemory();
        if (max != -1) {
            assertTrue("Max memory should be >= total memory", max >= total);
        }

        // Re‑invoke the method to ensure consistent values (total memory should stay the same)
        SystemUtilities.MemoryInfo info2 = SystemUtilities.getMemoryInfo();
        assertEquals("Total memory should be consistent across calls", total, info2.getTotalMemory());
    }
}
