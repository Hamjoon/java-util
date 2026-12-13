package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#getMemoryInfo()}.
 */
public class SystemUtilities_getMemoryInfo_3_STest {

    @Test
    public void testGetMemoryInfo() throws Exception {
        // Exercise the method under test
        MemoryInfo info = SystemUtilities.getMemoryInfo();

        // Basic sanity checks
        assertNotNull("MemoryInfo should not be null", info);

        // Use reflection to read the fields (the API of MemoryInfo is not public in this context)
        Class<?> miClass = info.getClass();

        Field totalField = miClass.getDeclaredField("totalMemory");
        totalField.setAccessible(true);
        long totalMemory = totalField.getLong(info);

        Field freeField = miClass.getDeclaredField("freeMemory");
        freeField.setAccessible(true);
        long freeMemory = freeField.getLong(info);

        Field maxField = miClass.getDeclaredField("maxMemory");
        maxField.setAccessible(true);
        long maxMemory = maxField.getLong(info);

        // Verify that the values are consistent with the JVM Runtime
        Runtime rt = Runtime.getRuntime();

        assertEquals("totalMemory should match Runtime.totalMemory()", rt.totalMemory(), totalMemory);
        assertEquals("freeMemory should match Runtime.freeMemory()", rt.freeMemory(), freeMemory);
        assertEquals("maxMemory should match Runtime.maxMemory()", rt.maxMemory(), maxMemory);

        // Additional logical checks
        assertTrue("totalMemory must be non‑negative", totalMemory >= 0);
        assertTrue("freeMemory must be non‑negative", freeMemory >= 0);
        assertTrue("maxMemory must be non‑negative", maxMemory >= 0);
        assertTrue("freeMemory cannot exceed totalMemory", freeMemory <= totalMemory);
        assertTrue("totalMemory cannot exceed maxMemory", totalMemory <= maxMemory);
    }
}
