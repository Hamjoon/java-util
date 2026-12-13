package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactSet}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactSet_getNewSet_21_STest {

    /**
     * Simple subclass that makes {@code getNewSet()} visible for testing.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {
        public Set<E> publicGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a CompactSet and populate it with a value
        TestCompactSet<String> compactSet = new TestCompactSet<>();
        compactSet.add("first");

        // Act: obtain a fresh Set via the protected method
        Set<String> freshSet = compactSet.publicGetNewSet();

        // Assert: the returned Set is not null
        assertNotNull("getNewSet() should never return null", freshSet);

        // Assert: the Set is empty (a brand‑new collection)
        assertTrue("The new Set must be empty", freshSet.isEmpty());

        // Assert: the Set is a mutable implementation (HashSet is the default)
        freshSet.add("newElement");
        assertEquals("After adding an element the Set size should be 1", 1, freshSet.size());

        // Assert: the returned Set is a different instance from the CompactSet itself
        assertNotSame("The new Set must be a distinct object", compactSet, freshSet);

        // Optional: verify the concrete type – CompactSet uses a HashSet for its backing Set
        assertTrue("The concrete type should be a HashSet", freshSet instanceof HashSet);
    }
}
