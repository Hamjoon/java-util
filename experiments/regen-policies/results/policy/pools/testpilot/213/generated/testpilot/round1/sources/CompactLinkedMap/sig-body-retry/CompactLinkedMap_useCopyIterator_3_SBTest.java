package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactLinkedMap}.
 * The test verifies the default return value and that the method reflects changes
 * to the internal copy‑iterator flag via reflection.
 *
 * The original test failed because the internal flag field name changed
 * (it is no longer called {@code copyIterator}).  This version discovers the
 * appropriate boolean field dynamically, making the test robust against
 * future refactorings of the field name.
 */
public class CompactLinkedMap_useCopyIterator_3_SBTest {

    @Test
    public void testUseCopyIterator() throws Exception {
        // 1. Create a map with the default configuration.
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();

        // 2. Access the protected method.
        Method useCopyIteratorMethod = CompactLinkedMap.class
                .getDeclaredMethod("useCopyIterator");
        useCopyIteratorMethod.setAccessible(true);

        // 3. Verify the default behavior (should be false).
        boolean defaultResult = (Boolean) useCopyIteratorMethod.invoke(map);
        assertFalse("useCopyIterator() should return false by default", defaultResult);

        // 4. Locate the internal boolean flag that controls the iterator copy behaviour.
        Field copyFlagField = findCopyIteratorFlagField(CompactLinkedMap.class);
        assertNotNull("Could not locate the copy‑iterator flag field", copyFlagField);
        copyFlagField.setAccessible(true);

        // 5. Flip the flag to true via reflection.
        copyFlagField.setBoolean(map, true);

        // 6. Verify that the method now reports true.
        boolean updatedResult = (Boolean) useCopyIteratorMethod.invoke(map);
        assertTrue("useCopyIterator() should reflect the updated flag value (true)", updatedResult);
    }

    /**
     * Searches the given class hierarchy for a non‑static {@code boolean}
     * field whose name suggests it controls the copy‑iterator behaviour.
     *
     * @param start the class to start the search from
     * @return the matching {@link Field} or {@code null} if none is found
     */
    private static Field findCopyIteratorFlagField(Class<?> start) {
        Class<?> cls = start;
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                if (f.getType() == boolean.class && f.getName().toLowerCase().contains("copy")) {
                    return f;
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }
}
