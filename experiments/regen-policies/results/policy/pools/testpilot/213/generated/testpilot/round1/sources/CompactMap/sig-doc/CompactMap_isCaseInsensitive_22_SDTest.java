package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactMap}.
 * The default implementation should return {@code false}. A subclass that
 * overrides the method should return the overridden value.
 */
public class CompactMap_isCaseInsensitive_22_SDTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // ----- Default CompactMap (should be case‑sensitive) -----
        CompactMap<String, Integer> defaultMap = new CompactMap<>();

        Method isCaseInsensitiveMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);
        boolean defaultResult = (Boolean) isCaseInsensitiveMethod.invoke(defaultMap);
        assertFalse("Default CompactMap should be case‑sensitive (isCaseInsensitive == false)", defaultResult);

        // ----- Subclass that overrides to be case‑insensitive -----
        class CaseInsensitiveMap extends CompactMap<String, Integer> {
            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }
        }

        CompactMap<String, Integer> overriddenMap = new CaseInsensitiveMap();
        boolean overriddenResult = (Boolean) isCaseInsensitiveMethod.invoke(overriddenMap);
        assertTrue("Overridden CompactMap should be case‑insensitive (isCaseInsensitive == true)", overriddenResult);
    }
}
