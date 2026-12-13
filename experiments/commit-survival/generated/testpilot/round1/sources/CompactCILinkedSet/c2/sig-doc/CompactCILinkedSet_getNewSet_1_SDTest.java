package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class CompactCILinkedSet_getNewSet_1_SDTest {

    /**
     * Subclass that makes the protected {@code getNewSet()} method visible for testing.
     */
    private static class TestableCompactCILinkedSet<E> extends CompactCILinkedSet<E> {
        TestableCompactCILinkedSet(int compactSize) {
            super(compactSize);
        }

        /**
         * Exposes the protected {@code getNewSet()} method.
         */
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Use a small compact size so the class will switch to a new Set when needed.
        TestableCompactCILinkedSet<String> set = new TestableCompactCILinkedSet<>(2);

        // Call the protected method via the public wrapper.
        Set<String> newSet1 = set.exposeGetNewSet();
        Set<String> newSet2 = set.exposeGetNewSet();

        // The returned Set must be non‑null.
        assertNotNull("getNewSet() should never return null", newSet1);
        // It must be empty.
        assertTrue("Newly created set must be empty", newSet1.isEmpty());
        // Two successive calls must return distinct instances.
        assertNotSame("Each call to getNewSet() should return a new Set instance", newSet1, newSet2);
        // The returned Set must be a Set (compile‑time guarantee, but we double‑check at runtime).
        assertTrue("Returned object must implement Set", newSet1 instanceof Set);
    }
}
