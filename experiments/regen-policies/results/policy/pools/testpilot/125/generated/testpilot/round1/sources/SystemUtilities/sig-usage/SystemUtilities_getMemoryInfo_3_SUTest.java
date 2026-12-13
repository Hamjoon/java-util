package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#getMemoryInfo()}.
 */
public class SystemUtilities_getMemoryInfo_3_SUTest {

    @Test
    public void testGetMemoryInfo() {
        // Act
        SystemUtilities.MemoryInfo memoryInfo = SystemUtilities.getMemoryInfo();

        // Assert that we received a non‑null object
        assertNotNull("MemoryInfo should not be null", memoryInfo);

        // The values reported by the JVM should be non‑negative (max may be -1 if undefined)
        assertThat("Total memory should be >= 0", memoryInfo.getTotalMemory(), Matchers.greaterThanOrEqualTo(0L));
        assertThat("Free memory should be >= 0", memoryInfo.getFreeMemory(), Matchers.greaterThanOrEqualTo(0L));
        assertThat("Max memory should be >= -1", memoryInfo.getMaxMemory(), Matchers.greaterThanOrEqualTo(-1L));

        // Total memory must be at least as large as free memory
        assertTrue("Total memory should be >= free memory",
                memoryInfo.getTotalMemory() >= memoryInfo.getFreeMemory());

        // If the JVM reports a maximum memory limit (> 0), total memory must not exceed it
        if (memoryInfo.getMaxMemory() > 0) {
            assertTrue("Total memory should be <= max memory",
                    memoryInfo.getTotalMemory() <= memoryInfo.getMaxMemory());
        }
    }
}
