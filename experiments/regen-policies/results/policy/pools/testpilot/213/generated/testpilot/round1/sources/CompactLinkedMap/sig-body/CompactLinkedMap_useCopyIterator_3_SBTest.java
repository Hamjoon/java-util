package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactLinkedMap}.
 * The test verifies the default return value and that the method reflects changes
 * to the internal {@code copyIterator} flag via reflection.
 */
public class CompactLinkedMap_useCopyIterator_3_SBTest {

    @Test
    public void testUseCopyIterator() throws Exception {
        // Create a map with the default configuration.
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();

        // Access the protected method.
        Method useCopyIteratorMethod = CompactLinkedMap.class
                .getDeclaredMethod("useCopyIterator");
        useCopyIteratorMethod.setAccessible(true);

        // 1. Verify the default behavior (should be false).
        boolean defaultResult = (Boolean) useCopyIteratorMethod.invoke(map);
        assertFalse("useCopyIterator() should return false by default", defaultResult);

        // 2. Flip the internal flag to true via reflection.
        Field copyIteratorField = CompactLinkedMap.class
                .getDeclaredField("copyIterator");
        copyIteratorField.setAccessible(true);
        copyIteratorField.set(map, Boolean.TRUE);

        // Verify that the method now reports true.
        boolean updatedResult = (Boolean) useCopyIteratorMethod.invoke(map);
        assertTrue("useCopyIterator() should reflect the updated flag value (true)", updatedResult);
    }
}
