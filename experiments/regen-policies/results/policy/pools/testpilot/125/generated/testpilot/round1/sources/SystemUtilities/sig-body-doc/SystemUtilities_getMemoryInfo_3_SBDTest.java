package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getMemoryInfo_3_SBDTest {

    @Test
    public void testGetMemoryInfo() {
        // Obtain the MemoryInfo from the utility class
        MemoryInfo info = SystemUtilities.getMemoryInfo();

        // Obtain the same values directly from the Runtime instance
        Runtime runtime = Runtime.getRuntime();
        long total = runtime.totalMemory();
        long free  = runtime.freeMemory();
        long max   = runtime.maxMemory();

        // Verify that the values reported by SystemUtilities match the Runtime values
        assertThat(info.getTotalMemory(), equalTo(total));
        assertThat(info.getFreeMemory(), equalTo(free));
        assertThat(info.getMaxMemory(), equalTo(max));

        // Additional sanity checks on the relationship between the three numbers
        assertThat("totalMemory should be non‑negative", total, greaterThanOrEqualTo(0L));
        assertThat("freeMemory should be non‑negative", free, greaterThanOrEqualTo(0L));
        assertThat("maxMemory should be non‑negative", max, greaterThanOrEqualTo(0L));

        assertThat("totalMemory should be less than or equal to maxMemory", total, lessThanOrEqualTo(max));
        assertThat("freeMemory should be less than or equal to totalMemory", free, lessThanOrEqualTo(total));
    }
}
