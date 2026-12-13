package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getMemoryInfo_3_SDTest {

    @Test
    public void testGetMemoryInfo() {
        // Invoke the method under test
        MemoryInfo info = SystemUtilities.getMemoryInfo();

        // Basic sanity checks – the object must not be null
        assertNotNull("MemoryInfo should not be null", info);

        // The total memory reported by the JVM should be a positive number
        long total = info.getTotalMemory();
        assertTrue("Total memory should be > 0", total > 0L);

        // Free memory cannot be negative and must be less than or equal to total
        long free = info.getFreeMemory();
        assertTrue("Free memory should be >= 0", free >= 0L);
        assertTrue("Free memory should be <= total memory", free <= total);

        // Max memory reported should be at least as large as total memory
        long max = info.getMaxMemory();
        assertTrue("Max memory should be >= total memory", max >= total);

        // Used memory is derived from total and free; verify the relationship
        long used = info.getUsedMemory();
        assertEquals("Used memory should equal total - free", total - free, used);
    }
}
