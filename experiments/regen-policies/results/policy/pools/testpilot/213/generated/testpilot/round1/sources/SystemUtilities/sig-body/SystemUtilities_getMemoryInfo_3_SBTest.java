package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getMemoryInfo_3_SBTest {

    @Test
    public void testGetMemoryInfo() {
        // Arrange – capture the current Runtime memory statistics
        Runtime runtime = Runtime.getRuntime();
        long expectedTotal = runtime.totalMemory();
        long expectedFree  = runtime.freeMemory();
        long expectedMax   = runtime.maxMemory();

        // Act – invoke the method under test
        MemoryInfo info = SystemUtilities.getMemoryInfo();

        // Assert – the MemoryInfo values must match the Runtime values
        assertEquals("totalMemory does not match", expectedTotal, info.getTotalMemory());
        assertEquals("freeMemory does not match", expectedFree, info.getFreeMemory());
        assertEquals("maxMemory does not match", expectedMax, info.getMaxMemory());

        // Additional sanity checks using Hamcrest matchers
        assertThat("freeMemory should be <= totalMemory",
                info.getFreeMemory(), lessThanOrEqualTo(info.getTotalMemory()));
        // maxMemory can be undefined (-1) on some JVMs; handle that gracefully
        if (expectedMax > 0) {
            assertThat("totalMemory should be <= maxMemory",
                    info.getTotalMemory(), lessThanOrEqualTo(info.getMaxMemory()));
        }
    }
}
