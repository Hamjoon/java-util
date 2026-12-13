package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactLinkedMap}.
 * The test accesses the method via a package‑private subclass that exposes it,
 * and manipulates the internal {@code copyIterator} flag via reflection.
 *
 * The original test failed because the {@code copyIterator} field is declared in a
 * superclass of {@link CompactLinkedMap}.  The fix walks the class hierarchy
 * until the field is found, making the test robust against implementation changes.
 */
public class CompactLinkedMap_useCopyIterator_3_STest {

    /**
     * Simple subclass that makes the protected method {@code useCopyIterator()}
     * publicly accessible for testing.
     */
    static class TestMap extends CompactLinkedMap<Object, Object> {
        TestMap() {
            super();
        }

        /** Exposes the protected method. */
        public boolean exposeUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() throws Exception {
        // Create the test map and verify the default state (should be false).
        TestMap map = new TestMap();
        assertFalse("Default useCopyIterator should be false", map.exposeUseCopyIterator());

        // Locate the private 'copyIterator' field, walking up the class hierarchy if necessary.
        Field copyIterField = null;
        Class<?> clazz = CompactLinkedMap.class;
        while (clazz != null) {
            try {
                copyIterField = clazz.getDeclaredField("copyIterator");
                break;
            } catch (NoSuchFieldException ignored) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Field 'copyIterator' not found in CompactLinkedMap hierarchy", copyIterField);
        copyIterField.setAccessible(true);
        copyIterField.setBoolean(map, true);

        // Verify that the protected method now reports true.
        assertTrue("useCopyIterator should reflect the updated flag", map.exposeUseCopyIterator());
    }
}
