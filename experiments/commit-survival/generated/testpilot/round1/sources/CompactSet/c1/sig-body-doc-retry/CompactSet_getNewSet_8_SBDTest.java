package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactSet}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactSet_getNewSet_8_SBDTest {

    /**
     * Simple subclass that makes {@code getNewSet()} visible for testing.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {
        TestCompactSet() {
            // CompactSet does not have a constructor that takes an int; it expects a Collection.
            // Passing an empty collection satisfies the required signature.
            super(Collections.emptySet());
        }

        /** Exposes the protected {@code getNewSet()} method. */
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a CompactSet (the internal compact size is irrelevant for this test).
        TestCompactSet<String> compactSet = new TestCompactSet<>();

        // Act: obtain a new set via the exposed method.
        Set<String> newSet1 = compactSet.exposeGetNewSet();
        Set<String> newSet2 = compactSet.exposeGetNewSet();

        // Assert: the returned set is non‑null, empty, a HashSet, and a fresh instance each call.
        assertNotNull("getNewSet() should never return null", newSet1);
        assertTrue("The new set must be empty", newSet1.isEmpty());
        assertTrue("The new set should be a HashSet", newSet1 instanceof HashSet);
        assertNotSame("Each call to getNewSet() must return a distinct instance", newSet1, newSet2);
    }
}
