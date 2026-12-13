package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for the protected {@code compactSize()} method of {@link CompactMap}.
 */
public class CompactMap_compactSize_22_SBDTest {

    @Test
    public void testCompactSize() throws Exception {
        // 1. Verify the default implementation returns the documented default (70)
        CompactMap<String, String> defaultMap = new CompactMap<>();
        Method defaultMethod = CompactMap.class.getDeclaredMethod("compactSize");
        defaultMethod.setAccessible(true);
        int defaultSize = (int) defaultMethod.invoke(defaultMap);
        assertEquals("Default compactSize should be 70", 70, defaultSize);

        // 2. Verify that a subclass can override the protected method and the new value is returned
        CompactMap<String, String> overriddenMap = new CompactMap<String, String>() {
            @Override
            protected int compactSize() {
                return 100;
            }
        };
        Method overriddenMethod = overriddenMap.getClass().getDeclaredMethod("compactSize");
        overriddenMethod.setAccessible(true);
        int overriddenSize = (int) overriddenMethod.invoke(overriddenMap);
        assertEquals("Overridden compactSize should be 100", 100, overriddenSize);
    }
}
