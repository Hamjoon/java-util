package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactCILinkedMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 * The internal {@code useCopyIterator} flag is manipulated through reflection to
 * verify that the method returns the correct value.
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

        // The default value is implementation‑specific; we only assert that it can be changed.
        // Obtain the private field that stores the flag.
        Field flagField = CompactCILinkedMap.class.getDeclaredField("useCopyIterator");
        flagField.setAccessible(true);

        // Set the flag to true and verify the method reflects the change.
        flagField.set(map, Boolean.TRUE);
        assertTrue("useCopyIterator() should return true after the flag is set to true",
                map.callUseCopyIterator());

        // Set the flag to false and verify the method reflects the change.
        flagField.set(map, Boolean.FALSE);
        assertFalse("useCopyIterator() should return false after the flag is set to false",
                map.callUseCopyIterator());
    }
}
