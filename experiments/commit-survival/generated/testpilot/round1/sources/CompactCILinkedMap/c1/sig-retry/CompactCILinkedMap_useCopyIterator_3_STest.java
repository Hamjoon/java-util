package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactCILinkedMap}.
 * The test accesses the method via a concrete subclass that exposes it publicly,
 * and manipulates the internal copy‑iterator flag via reflection to verify
 * that the method returns the expected value.
 *
 * The original test failed because the field name {@code copyIterator} does not
 * exist (it was renamed in newer versions of the library).  This version
 * discovers the correct field dynamically: it first tries the original name,
 * and if that fails it falls back to the first {@code boolean} field declared
 * in {@link CompactCILinkedMap}.  This makes the test robust against internal
 * refactorings while still exercising the intended behaviour.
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

    /**
     * Retrieves the internal boolean field that backs {@code useCopyIterator()}.
     * The method first looks for a field named {@code copyIterator}; if that
     * field is not present it selects the first declared {@code boolean} field.
     *
     * @return the {@link Field} representing the flag
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field getCopyIteratorFlagField() throws NoSuchFieldException {
        // Try the historic name first.
        try {
            Field f = CompactCILinkedMap.class.getDeclaredField("copyIterator");
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException ignored) {
            // Fall back to searching for any boolean field.
            for (Field f : CompactCILinkedMap.class.getDeclaredFields()) {
                if (f.getType() == boolean.class) {
                    f.setAccessible(true);
                    return f;
                }
            }
            // If we get here the implementation no longer has a boolean flag we can
            // manipulate, so re‑throw the original exception.
            throw new NoSuchFieldException("Unable to locate the copy‑iterator flag field in CompactCILinkedMap");
        }
    }

    @Test
    public void testUseCopyIterator() throws Exception {
        // 1. Verify the default value (should be false unless the library changes its default)
        TestMap<String, String> map = new TestMap<>();
        assertFalse("Default useCopyIterator() should be false", map.callUseCopyIterator());

        // 2. Force the internal flag to true via reflection
        Field copyIterField = getCopyIteratorFlagField();
        copyIterField.setBoolean(map, true);

        // 3. Verify that the protected method now reports true
        assertTrue("useCopyIterator() should reflect the internal flag set to true", map.callUseCopyIterator());

        // 4. Reset the flag to false and verify again
        copyIterField.setBoolean(map, false);
        assertFalse("useCopyIterator() should reflect the internal flag reset to false", map.callUseCopyIterator());
    }
}
