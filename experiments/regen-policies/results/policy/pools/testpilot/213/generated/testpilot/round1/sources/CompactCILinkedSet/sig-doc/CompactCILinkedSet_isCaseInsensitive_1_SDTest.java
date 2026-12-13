package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCILinkedSet}.
 * <p>
 * Because the method is protected we expose it through a small concrete subclass that
 * simply forwards the call to the super implementation. The test verifies that the
 * flag supplied to the constructor is reflected by the method.
 */
public class CompactCILinkedSet_isCaseInsensitive_1_SDTest {

    /**
     * Simple concrete subclass that makes the protected {@code isCaseInsensitive()}
     * method publicly accessible.
     */
    private static class ExposedCompactCILinkedSet extends CompactCILinkedSet {
        /**
         * Creates a set with the given case‑insensitivity flag.
         *
         * @param caseInsensitive {@code true} for case‑insensitive behavior,
         *                        {@code false} otherwise
         */
        public ExposedCompactCILinkedSet(boolean caseInsensitive) {
            super(caseInsensitive);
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
