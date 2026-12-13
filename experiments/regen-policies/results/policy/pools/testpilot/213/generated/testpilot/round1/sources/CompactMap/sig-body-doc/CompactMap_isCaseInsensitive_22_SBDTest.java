package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for the protected {@code isCaseInsensitive()} method of {@link CompactMap}.
 */
public class CompactMap_isCaseInsensitive_22_SBDTest {

    @Test
    public void testIsCaseInsensitive() {
        // ----- 1. Verify the default implementation returns false (case‑sensitive) -----
        CompactMap<Object, Object> defaultMap = new CompactMap<>();
        try {
            Method isCaseInsensitive = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
            isCaseInsensitive.setAccessible(true);
            boolean result = (Boolean) isCaseInsensitive.invoke(defaultMap);
            assertFalse("Default CompactMap should be case‑sensitive (isCaseInsensitive == false)", result);
        } catch (Exception e) {
            fail("Unable to invoke isCaseInsensitive on default CompactMap: " + e);
        }

        // ----- 2. Verify an overridden implementation can return true (case‑insensitive) -----
        CompactMap<Object, Object> overriddenMap = new CompactMap<Object, Object>() {
            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }
        };
        try {
            Method isCaseInsensitive = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
            isCaseInsensitive.setAccessible(true);
            boolean result = (Boolean) isCaseInsensitive.invoke(overriddenMap);
            assertTrue("Overridden CompactMap should report case‑insensitive (isCaseInsensitive == true)", result);
        } catch (Exception e) {
            fail("Unable to invoke isCaseInsensitive on overridden CompactMap: " + e);
        }
    }
}
