package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;
import java.util.Set;
import java.util.HashSet;
import java.util.LinkedHashSet;
import static org.junit.Assert.*;

public class CompactLinkedSet_getNewSet_1_SDTest {

    /**
     * Subclass that makes the protected {@code getNewSet()} method visible for testing.
     */
    private static class ExposedCompactLinkedSet<E> extends CompactLinkedSet<E> {
        // Use the same constructors as the parent (default constructor is sufficient for this test)
        public ExposedCompactLinkedSet() {
            super();
        }

        /**
         * Public wrapper around the protected method.
         */
        public Set<E> callGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange – create an instance of the subclass that can expose the protected method
        ExposedCompactLinkedSet<String> set = new ExposedCompactLinkedSet<>();

        // Act – obtain a new Set instance via the protected method
        Set<String> newSet = set.callGetNewSet();

        // Assert – the returned Set must be non‑null, empty and a fresh instance
        assertNotNull("getNewSet() should never return null", newSet);
        assertTrue("The Set returned by getNewSet() must be empty", newSet.isEmpty());

        // A second call must produce a different (independent) Set instance
        Set<String> anotherSet = set.callGetNewSet();
        assertNotSame("Each call to getNewSet() should return a new Set instance", newSet, anotherSet);
        assertTrue("The second Set must also be empty", anotherSet.isEmpty());

        // The concrete implementation used by CompactLinkedSet is expected to be a HashSet
        // (or a LinkedHashSet in some versions). Accept either.
        boolean isExpectedType = newSet instanceof HashSet || newSet instanceof LinkedHashSet;
        assertTrue("The Set returned by getNewSet() should be a HashSet or LinkedHashSet", isExpectedType);
    }
}
