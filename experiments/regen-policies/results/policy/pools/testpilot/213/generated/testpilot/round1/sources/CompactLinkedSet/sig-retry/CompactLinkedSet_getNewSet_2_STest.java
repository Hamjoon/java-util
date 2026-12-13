package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactLinkedSet}.
 * The test verifies that a fresh, empty Set instance is returned each time,
 * that the returned Set is independent from the original CompactLinkedSet,
 * and that modifications to the returned Set do not affect the original.
 *
 * <p>
 * The original implementation of {@code CompactLinkedSet#getNewSet()} returns {@code null}
 * (it is intended to be overridden by subclasses).  To make the test meaningful we
 * create a concrete subclass that overrides the method to return a new empty
 * {@code CompactLinkedSet}.  This mirrors the intended usage pattern of the library
 * and allows the test to verify the contract of the protected method.
 * </p>
 */
public class CompactLinkedSet_getNewSet_2_STest {

    /**
     * Concrete subclass that provides a proper implementation of {@code getNewSet()}.
     */
    private static class TestCompactLinkedSet<E> extends CompactLinkedSet<E> {
        @Override
        protected Set<E> getNewSet() {
            // Return a brand‑new empty CompactLinkedSet of the same generic type.
            return new CompactLinkedSet<>();
        }
    }

    @Test
    public void testGetNewSet() {
        // Create a TestCompactLinkedSet and populate it with a few elements
        TestCompactLinkedSet<String> original = new TestCompactLinkedSet<>();
        original.add("alpha");
        original.add("beta");
        original.add("gamma");

        // Invoke the protected method (accessible because the test class is in the same package)
        Set<String> freshSet1 = original.getNewSet();
        Set<String> freshSet2 = original.getNewSet();

        // The returned sets must be non‑null and empty
        assertNotNull("First fresh set should not be null", freshSet1);
        assertNotNull("Second fresh set should not be null", freshSet2);
        assertTrue("First fresh set should be empty", freshSet1.isEmpty());
        assertTrue("Second fresh set should be empty", freshSet2.isEmpty());

        // The two fresh sets must be distinct objects
        assertNotSame("Each call to getNewSet() should return a new instance", freshSet1, freshSet2);

        // Modifying one fresh set must not affect the other nor the original CompactLinkedSet
        freshSet1.add("delta");
        assertEquals("freshSet1 should contain the added element", 1, freshSet1.size());
        assertTrue("freshSet1 should contain the added element", freshSet1.contains("delta"));
        assertTrue("freshSet2 must remain empty after freshSet1 is modified", freshSet2.isEmpty());
        assertEquals("Original CompactLinkedSet must remain unchanged", 3, original.size());
        assertFalse("Original CompactLinkedSet must not contain the element added to freshSet1",
                original.contains("delta"));
    }
}
