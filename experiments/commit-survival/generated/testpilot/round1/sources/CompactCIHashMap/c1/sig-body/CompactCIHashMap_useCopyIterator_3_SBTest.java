package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for the protected {@code useCopyIterator()} method of {@link CompactCIHashMap}.
 */
public class CompactCIHashMap_useCopyIterator_3_SBTest {

    /**
     * Verifies that the default implementation of {@code useCopyIterator()} returns {@code false}
     * and that a subclass can override it to return {@code true}.
     */
    @Test
    public void testUseCopyIterator() throws Exception {
        // ----- Default behavior (should be false) -----
        CompactCIHashMap<String, String> defaultMap = new CompactCIHashMap<>();
        Method defaultMethod = CompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
        defaultMethod.setAccessible(true);
        boolean defaultResult = (Boolean) defaultMethod.invoke(defaultMap);
        assertFalse("Default useCopyIterator() should return false", defaultResult);

        // ----- Overridden behavior (should be true) -----
        class OverriddenMap extends CompactCIHashMap<String, String> {
            @Override
            protected boolean useCopyIterator() {
                return true;
            }
        }
        OverriddenMap overriddenMap = new OverriddenMap();
        Method overriddenMethod = OverriddenMap.class.getDeclaredMethod("useCopyIterator");
        overriddenMethod.setAccessible(true);
        boolean overriddenResult = (Boolean) overriddenMethod.invoke(overriddenMap);
        assertTrue("Overridden useCopyIterator() should return true", overriddenResult);
    }
}
