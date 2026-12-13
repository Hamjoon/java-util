package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCILinkedSet}.
 * <p>
 * Because the method is protected we expose it through a small concrete subclass that
 * simply forwards the call to the super implementation. The test verifies that the
 * flag supplied to the constructor is reflected by the method.
 *
 * The original test tried to call a non‑existent {@code CompactCILinkedSet(boolean)}
 * constructor, which caused a compilation error.  The class only provides a no‑arg
 * constructor, so we create the instance with that constructor and then set the
 * internal {@code caseInsensitive} flag via reflection.  This allows us to test the
 * real implementation of {@code isCaseInsensitive()} without modifying the library
 * code.
 */
public class CompactCILinkedSet_isCaseInsensitive_1_SDTest {

    /**
     * Simple concrete subclass that makes the protected {@code isCaseInsensitive()}
     * method publicly accessible.
     *
     * The constructor accepts the desired case‑insensitivity flag, creates the
     * superclass instance using the no‑arg constructor, and then injects the flag
     * into the private field that backs {@code isCaseInsensitive()}.
     */
    private static class ExposedCompactCILinkedSet extends CompactCILinkedSet {
        /**
         * Creates a set with the given case‑insensitivity flag.
         *
         * @param caseInsensitive {@code true} for case‑insensitive behavior,
         *                        {@code false} otherwise
         */
        public ExposedCompactCILinkedSet(boolean caseInsensitive) {
            super(); // use the public no‑arg constructor
            setCaseInsensitiveFlag(caseInsensitive);
        }

        /** Uses reflection to set the private {@code caseInsensitive} field. */
        private void setCaseInsensitiveFlag(boolean value) {
            try {
                // The field name in the current library version is "caseInsensitive".
                // If the implementation changes, adjust the name accordingly.
                Field f = CompactCILinkedSet.class.getDeclaredField("caseInsensitive");
                f.setAccessible(true);
                f.set(this, value);
            } catch (NoSuchFieldException e) {
                // Fallback for older versions where the field might be named differently.
                try {
                    Field f = CompactCILinkedSet.class.getDeclaredField("ignoreCase");
                    f.setAccessible(true);
                    f.set(this, value);
                } catch (Exception ex) {
                    throw new RuntimeException("Unable to set case‑insensitivity flag via reflection", ex);
                }
            } catch (Exception e) {
                throw new RuntimeException("Unable to set case‑insensitivity flag via reflection", e);
            }
        }

        /**
         * Public wrapper around the protected method under test.
         *
         * @return the value of the internal case‑insensitivity flag
         */
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // Case‑insensitive instance – the method should return true
        ExposedCompactCILinkedSet ciSet = new ExposedCompactCILinkedSet(true);
        assertTrue("Expected isCaseInsensitive() to return true for a case‑insensitive set",
                ciSet.exposeIsCaseInsensitive());

        // Case‑sensitive instance – the method should return false
        ExposedCompactCILinkedSet csSet = new ExposedCompactCILinkedSet(false);
        assertFalse("Expected isCaseInsensitive() to return false for a case‑sensitive set",
                csSet.exposeIsCaseInsensitive());
    }
}
