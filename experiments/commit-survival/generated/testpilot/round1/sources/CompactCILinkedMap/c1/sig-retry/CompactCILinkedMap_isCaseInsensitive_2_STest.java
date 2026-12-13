package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCILinkedMap}.
 * <p>
 * The original test tried to call a non‑existent {@code CompactCILinkedMap(boolean)} constructor,
 * which caused a compilation error.  The map only provides a no‑arg constructor (and a
 * {@code CompactCILinkedMap(Map)} constructor).  To be able to set the case‑insensitivity flag
 * we create a subclass that invokes the no‑arg constructor and then uses reflection to set the
 * private {@code caseInsensitive} field directly.
 */
public class CompactCILinkedMap_isCaseInsensitive_2_STest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method for testing.
     * It also allows the case‑insensitivity flag to be set via reflection.
     */
    private static class TestMap extends CompactCILinkedMap {
        /** Default constructor – leaves the map in its default (case‑sensitive) state. */
        TestMap() {
            super(); // default – case‑sensitive
        }

        /**
         * Constructor that forces the internal {@code caseInsensitive} flag.
         *
         * @param caseInsensitive the desired case‑insensitivity setting
         */
        TestMap(boolean caseInsensitive) {
            super(); // start with the default map
            // The field name in the current library version is "caseInsensitive".
            // If the implementation changes, this reflective block will surface the problem.
            try {
                java.lang.reflect.Field f = CompactCILinkedMap.class.getDeclaredField("caseInsensitive");
                f.setAccessible(true);
                f.set(this, caseInsensitive);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set caseInsensitive flag via reflection", e);
            }
        }

        /** Exposes the protected method for the test. */
        boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // Default construction should be case‑sensitive (i.e., false)
        TestMap defaultMap = new TestMap();
        assertFalse("Default map should be case‑sensitive", defaultMap.exposeIsCaseInsensitive());

        // Explicitly request a case‑insensitive map
        TestMap ciMap = new TestMap(true);
        assertTrue("Map constructed with true should be case‑insensitive", ciMap.exposeIsCaseInsensitive());

        // Explicitly request a case‑sensitive map
        TestMap csMap = new TestMap(false);
        assertFalse("Map constructed with false should be case‑sensitive", csMap.exposeIsCaseInsensitive());
    }
}
