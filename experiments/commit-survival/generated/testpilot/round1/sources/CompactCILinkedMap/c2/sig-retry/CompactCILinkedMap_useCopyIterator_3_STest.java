package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactCILinkedMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 * The internal flag that backs the method is located via reflection (the exact field
 * name is an implementation detail and may change between library versions).  The
 * test therefore searches for a non‑static {@code boolean} field whose name contains
 * the word “copy”.  Once the field is found the test toggles its value and verifies
 * that {@code useCopyIterator()} returns the expected result.
 */
public class CompactCILinkedMap_useCopyIterator_3_STest {

    /** Simple concrete subclass that makes the protected method public. */
    private static class ExposedMap extends CompactCILinkedMap {
        /** Exposes the protected {@code useCopyIterator()} method. */
        public boolean callUseCopyIterator() {
            return useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() throws Exception {
        ExposedMap map = new ExposedMap();

        // Locate the (non‑static) boolean field that stores the copy‑iterator flag.
        Field flagField = null;
        for (Field f : CompactCILinkedMap.class.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())
                && f.getType() == boolean.class
                && f.getName().toLowerCase().contains("copy")) {
                flagField = f;
                break;
            }
        }

        // If the field cannot be found, fail fast with a clear message.
        assertNotNull("Could not locate the boolean copy‑iterator flag in CompactCILinkedMap",
                      flagField);

        flagField.setAccessible(true);

        // Set the flag to true and verify the method reflects the change.
        flagField.setBoolean(map, true);
        assertTrue("useCopyIterator() should return true after the flag is set to true",
                map.callUseCopyIterator());

        // Set the flag to false and verify the method reflects the change.
        flagField.setBoolean(map, false);
        assertFalse("useCopyIterator() should return false after the flag is set to false",
                map.callUseCopyIterator());
    }
}
