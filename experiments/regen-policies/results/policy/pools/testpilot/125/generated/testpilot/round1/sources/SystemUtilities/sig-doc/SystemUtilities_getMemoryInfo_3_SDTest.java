package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getMemoryInfo_3_SDTest {

    @Test
    public void testGetMemoryInfo() {
        // Act: obtain the memory information from the utility class
        MemoryInfo info = SystemUtilities.getMemoryInfo();

        // Assert: the returned object must not be null
        assertNotNull("MemoryInfo should not be null", info);

        // The total memory reported by the JVM must be a positive number
        long total = info.getTotalMemory();
        assertTrue("Total memory should be > 0", total > 0);

        // The free memory reported must be non‑negative and not exceed total memory
        long free = info.getFreeMemory();
        assertTrue("Free memory should be >= 0", free >= 0);
        assertTrue("Free memory should be <= total memory", free <= total);

        // Used memory is derived from total – free; it must be non‑negative and consistent
        long used = info.getUsedMemory();
        assertEquals("Used memory should equal total - free", total - free, used);
        assertTrue("Used memory should be >= 0", used >= 0);

        // The toString representation should contain the three numeric values
        String description = info.toString();
        assertThat("toString should contain total memory", description, containsString(Long.toString(total)));
        assertThat("toString should contain free memory", description, containsString(Long.toString(free)));
        assertThat("toString should contain used memory", description, containsString(Long.toString(used)));
    }
}
