package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactCILinkedMap}.
 * The test accesses the method via a concrete subclass that exposes it publicly,
 * and manipulates the internal {@code copyIterator} flag via reflection to verify
 * that the method returns the expected value.
 */
public class CompactCILinkedMap_useCopyIterator_3_STest {

    /**
     * Simple concrete subclass that makes the protected {@code useCopyIterator()}
     * method visible for testing.
     */
    private static class TestMap<K, V> extends CompactCILinkedMap<K, V> {
        boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() throws Exception {
        // 1. Verify the default value (should be false unless the library changes its default)
        TestMap<String, String> map = new TestMap<>();
        assertFalse("Default useCopyIterator() should be false", map.callUseCopyIterator());

        // 2. Force the internal flag to true via reflection
        Field copyIterField = CompactCILinkedMap.class.getDeclaredField("copyIterator");
        copyIterField.setAccessible(true);
        copyIterField.setBoolean(map, true);

        // 3. Verify that the protected method now reports true
        assertTrue("useCopyIterator() should reflect the internal flag set to true", map.callUseCopyIterator());

        // 4. Reset the flag to false and verify again
        copyIterField.setBoolean(map, false);
        assertFalse("useCopyIterator() should reflect the internal flag reset to false", map.callUseCopyIterator());
    }
}
