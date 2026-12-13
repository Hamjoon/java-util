package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getMemoryInfo_3_SBDUTest {

    @Test
    public void testGetMemoryInfo() {
        // Obtain the MemoryInfo from the utility class
        MemoryInfo info = SystemUtilities.getMemoryInfo();

        // Obtain the same values directly from the Runtime
        Runtime runtime = Runtime.getRuntime();
        long expectedTotal = runtime.totalMemory();
        long expectedFree  = runtime.freeMemory();
        long expectedMax   = runtime.maxMemory();

        // Verify that the values match exactly
        assertEquals("Total memory should match Runtime.totalMemory()", expectedTotal, info.getTotalMemory());
        assertEquals("Free memory should match Runtime.freeMemory()", expectedFree, info.getFreeMemory());
        assertEquals("Max memory should match Runtime.maxMemory()", expectedMax, info.getMaxMemory());

        // Additional sanity checks – values must be non‑negative and total >= free
        assertThat("Total memory should be non‑negative", info.getTotalMemory(), greaterThanOrEqualTo(0L));
        assertThat("Free memory should be non‑negative", info.getFreeMemory(), greaterThanOrEqualTo(0L));
        assertThat("Max memory should be non‑negative", info.getMaxMemory(), greaterThanOrEqualTo(0L));
        assertThat("Total memory should be at least as large as free memory", 
                   info.getTotalMemory(), greaterThanOrEqualTo(info.getFreeMemory()));
    }
}
