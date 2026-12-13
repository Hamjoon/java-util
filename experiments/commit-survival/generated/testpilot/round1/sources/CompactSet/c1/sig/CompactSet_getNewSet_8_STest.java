package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactSet}.
 * The test uses a concrete subclass that exposes the protected method.
 */
public class CompactSet_getNewSet_8_STest {

    /** Simple subclass that makes {@code getNewSet()} publicly accessible. */
    private static class ExposedCompactSet<E> extends CompactSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a CompactSet with a few elements
        ExposedCompactSet<Integer> original = new ExposedCompactSet<>();
        original.add(1);
        original.add(2);
        original.add(3);
        assertEquals("Original set should contain three elements", 3, original.size());

        // Act: obtain a new set via the protected method
        Set<Integer> newSet = original.exposeGetNewSet();

        // Assert: the new set is a distinct, empty Set
        assertNotNull("Returned set must not be null", newSet);
        assertTrue("Returned set should be empty", newSet.isEmpty());
        assertNotSame("Returned set must be a different instance from the original", original, newSet);

        // Mutate the new set and verify the original is unaffected
        newSet.add(99);
        assertEquals("New set should now contain one element", 1, newSet.size());
        assertEquals("Original set size must remain unchanged", 3, original.size());
        assertFalse("Original set must not contain the element added to the new set", original.contains(99));
    }
}
