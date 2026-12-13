package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#getMemoryInfo()}.
 */
public class SystemUtilities_getMemoryInfo_3_SBTest {

    @Test
    public void testGetMemoryInfo() throws Exception {
        // Exercise the method under test
        Object memoryInfo = SystemUtilities.getMemoryInfo();
        assertNotNull("MemoryInfo should not be null", memoryInfo);

        // Use reflection to obtain the three fields that the implementation is known to expose
        Field totalField = memoryInfo.getClass().getDeclaredField("totalMemory");
        Field freeField  = memoryInfo.getClass().getDeclaredField("freeMemory");
        Field maxField   = memoryInfo.getClass().getDeclaredField("maxMemory");

        totalField.setAccessible(true);
        freeField.setAccessible(true);
        maxField.setAccessible(true);

        long total = (Long) totalField.get(memoryInfo);
        long free  = (Long) freeField.get(memoryInfo);
        long max   = (Long) maxField.get(memoryInfo);

        // Basic sanity checks – values must be non‑negative
        assertThat("totalMemory should be >= 0", total, Matchers.greaterThanOrEqualTo(0L));
        assertThat("freeMemory should be >= 0", free, Matchers.greaterThanOrEqualTo(0L));
        assertThat("maxMemory should be >= 0", max, Matchers.greaterThanOrEqualTo(0L));

        // Logical relationships between the three values
        assertThat("totalMemory should be >= freeMemory", total, Matchers.greaterThanOrEqualTo(free));
        assertThat("maxMemory should be >= totalMemory", max, Matchers.greaterThanOrEqualTo(total));
    }
}
