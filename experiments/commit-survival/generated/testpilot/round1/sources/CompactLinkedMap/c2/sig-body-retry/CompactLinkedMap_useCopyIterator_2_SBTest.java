package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactLinkedMap}.
 * The default implementation returns {@code false}. A subclass can override it,
 * and the overridden value should be observed.
 */
public class CompactLinkedMap_useCopyIterator_2_SBTest {

    @Test
    public void testUseCopyIterator() throws Exception {
        // 1. Verify the default implementation returns false via reflection.
        CompactLinkedMap<String, Integer> defaultMap = new CompactLinkedMap<>();
        Method useCopyIterMethod = CompactLinkedMap.class.getDeclaredMethod("useCopyIterator");
        useCopyIterMethod.setAccessible(true);
        boolean defaultResult = (Boolean) useCopyIterMethod.invoke(defaultMap);
        assertFalse("Default useCopyIterator() should return false", defaultResult);

        // 2. Verify that a subclass overriding the method sees the overridden value.
        class OverridingMap extends CompactLinkedMap<String, Integer> {
            @Override
            protected boolean useCopyIterator() {
                return true;
            }

            // Expose the protected method for the test, invoking the overridden version.
            public boolean callUseCopyIterator() {
                return useCopyIterator(); // calls the overridden method, not super
            }
        }

        OverridingMap overridingMap = new OverridingMap();
        assertTrue("Overridden useCopyIterator() should return true", overridingMap.callUseCopyIterator());
    }
}
