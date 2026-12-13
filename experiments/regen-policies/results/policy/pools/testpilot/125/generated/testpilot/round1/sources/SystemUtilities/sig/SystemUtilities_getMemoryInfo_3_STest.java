package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SystemUtilities#getMemoryInfo()}.
 */
public class SystemUtilities_getMemoryInfo_3_STest {

    @Test
    public void testGetMemoryInfo() throws Exception {
        // Invoke the method under test
        Object memoryInfo = SystemUtilities.getMemoryInfo();

        // Basic sanity checks
        assertNotNull("MemoryInfo should not be null", memoryInfo);

        // Use reflection to avoid compile‑time coupling to the exact API of MemoryInfo
        Class<?> miClass = memoryInfo.getClass();

        // totalMemory
        Field totalField = miClass.getDeclaredField("totalMemory");
        totalField.setAccessible(true);
        long totalMemory = (Long) totalField.get(memoryInfo);
        assertTrue("totalMemory should be non‑negative", totalMemory >= 0L);

        // freeMemory
        Field freeField = miClass.getDeclaredField("freeMemory");
        freeField.setAccessible(true);
        long freeMemory = (Long) freeField.get(memoryInfo);
        assertTrue("freeMemory should be non‑negative", freeMemory >= 0L);

        // maxMemory
        Field maxField = miClass.getDeclaredField("maxMemory");
        maxField.setAccessible(true);
        long maxMemory = (Long) maxField.get(memoryInfo);
        assertTrue("maxMemory should be non‑negative", maxMemory >= 0L);
    }
}
