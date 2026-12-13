package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SystemUtilities_getMemoryInfo_3_SBUTest {

    @Test
    public void testGetMemoryInfo() {
        // Obtain the MemoryInfo from the utility class
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();

        // Obtain the same values directly from Runtime for comparison
        Runtime runtime = Runtime.getRuntime();
        long expectedTotal = runtime.totalMemory();
        long expectedFree  = runtime.freeMemory();
        long expectedMax   = runtime.maxMemory();

        // Verify that the values match exactly
        assertEquals("Total memory should match Runtime.totalMemory()", expectedTotal, info.getTotalMemory());
        assertEquals("Free memory should match Runtime.freeMemory()", expectedFree, info.getFreeMemory());
        assertEquals("Max memory should match Runtime.maxMemory()", expectedMax, info.getMaxMemory());

        // Additional sanity checks using Hamcrest matchers
        assertThat("Total memory should be non‑negative", info.getTotalMemory(), Matchers.greaterThanOrEqualTo(0L));
        assertThat("Free memory should be non‑negative", info.getFreeMemory(), Matchers.greaterThanOrEqualTo(0L));
        assertThat("Max memory should be non‑negative", info.getMaxMemory(), Matchers.greaterThanOrEqualTo(0L));

        // Logical relationship checks
        assertTrue("Free memory cannot exceed total memory", info.getFreeMemory() <= info.getTotalMemory());
        // maxMemory can be Long.MAX_VALUE on some JVMs; only assert that total <= max when max is bounded
        if (info.getMaxMemory() != Long.MAX_VALUE) {
            assertTrue("Total memory cannot exceed max memory", info.getTotalMemory() <= info.getMaxMemory());
        }
    }
}
