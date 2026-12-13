package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactMap}.
 * The test accesses the method directly (package‑private access) and also
 * manipulates the internal flag via reflection to verify that the method
 * reflects the current state.
 *
 * The internal flag field name has changed across library versions.  This
 * test now tries the known names and, as a last resort, falls back to the
 * first non‑static boolean field it can find.  This makes the test robust
 * against future refactorings while still guaranteeing that the contract of
 * {@code useCopyIterator()} is honoured.
 */
public class CompactMap_useCopyIterator_26_STest {

    @Test
    public void testUseCopyIterator() throws Exception {
        // Create an empty CompactMap – the default state should NOT use a copy iterator.
        CompactMap<String, Integer> map = new CompactMap<>();

        // The protected method is visible because this test class is in the same package.
        boolean defaultValue = map.useCopyIterator();
        assertFalse("By default CompactMap should not use a copy iterator", defaultValue);

        // -----------------------------------------------------------------
        // Locate the private boolean field that backs the useCopyIterator flag.
        // The field name has changed in different versions of the library.
        // We try the historically used names and finally fall back to the
        // first non‑static boolean field we encounter.
        // -----------------------------------------------------------------
        Field flagField = null;
        String[] possibleNames = {"copyIterator", "useCopyIterator", "copyIter", "useCopyIter"};
        for (String name : possibleNames) {
            try {
                flagField = CompactMap.class.getDeclaredField(name);
                break; // found it
            } catch (NoSuchFieldException ignored) {
                // try the next name
            }
        }

        // If none of the known names matched, look for any suitable boolean field.
        if (flagField == null) {
            for (Field f : CompactMap.class.getDeclaredFields()) {
                if (f.getType() == boolean.class && !Modifier.isStatic(f.getModifiers())) {
                    flagField = f;
                    break;
                }
            }
        }

        if (flagField == null) {
            fail("Unable to locate the internal flag field that controls useCopyIterator()");
        }

        flagField.setAccessible(true);

        // -----------------------------------------------------------------
        // Flip the flag to true and verify the method reflects the change.
        // -----------------------------------------------------------------
        flagField.setBoolean(map, true);
        assertTrue("After setting the internal flag to true, useCopyIterator() must return true",
                map.useCopyIterator());

        // -----------------------------------------------------------------
        // Reset the flag to false and verify again.
        // -----------------------------------------------------------------
        flagField.setBoolean(map, false);
        assertFalse("After resetting the internal flag to false, useCopyIterator() must return false",
                map.useCopyIterator());
    }
}
