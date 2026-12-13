package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactMap}.
 * The default implementation should return {@code false} (case‑sensitive).
 * A subclass that overrides the method should return the overridden value.
 */
public class CompactMap_isCaseInsensitive_21_SBDTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify the default implementation (should be case‑sensitive)
        // -----------------------------------------------------------------
        CompactMap<String, Integer> defaultMap = new CompactMap<>();

        // Use reflection to call the protected method
        Method protectedMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        protectedMethod.setAccessible(true);
        boolean defaultResult = (Boolean) protectedMethod.invoke(defaultMap);

        assertFalse("Default CompactMap should be case‑sensitive (isCaseInsensitive == false)",
                defaultResult);

        // -----------------------------------------------------------------
        // 2. Verify an overridden implementation returns true
        // -----------------------------------------------------------------
        CompactMap<String, Integer> overriddenMap = new CompactMap<String, Integer>() {
            @Override
            protected boolean isCaseInsensitive() {
                return true; // force case‑insensitive behavior
            }

            // expose the protected method for direct call (optional, not used here)
            public boolean exposeIsCaseInsensitive() {
                return super.isCaseInsensitive();
            }
        };

        // Call the overridden method via the public wrapper to avoid reflection
        boolean overriddenResult = overriddenMap.exposeIsCaseInsensitive();

        assertTrue("Overridden CompactMap should report case‑insensitive (isCaseInsensitive == true)",
                overriddenResult);
    }
}
