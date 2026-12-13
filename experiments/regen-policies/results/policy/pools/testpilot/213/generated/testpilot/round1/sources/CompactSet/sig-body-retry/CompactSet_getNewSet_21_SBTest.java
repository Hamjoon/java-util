package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for the protected {@code getNewSet()} method of {@link CompactSet}.
 *
 * The original test failed because {@code getNewSet()} returns {@code null}
 * when the {@link CompactSet} is still in its empty (compact) state.  Adding
 * at least one element forces the internal representation to switch to a
 * mutable {@link java.util.Set}, after which {@code getNewSet()} returns a
 * concrete, non‑null {@link HashSet} instance.
 */
public class CompactSet_getNewSet_21_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getNewSet()} method.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create an instance of the test subclass and force it out of the
        // empty compact representation by adding a single element.
        TestCompactSet<String> compactSet = new TestCompactSet<>();
        compactSet.add("seed");               // triggers internal Set creation

        // Act: obtain a new set via the protected method
        Set<String> newSet = compactSet.exposeGetNewSet();

        // Assert: the returned set should be non‑null and empty
        assertNotNull("getNewSet() should not return null after the CompactSet is populated", newSet);
        assertTrue("The new set should be empty", newSet.isEmpty());

        // Assert: the concrete type should be a mutable Set implementation (HashSet is the default)
        assertTrue("The new set should be an instance of HashSet",
                newSet instanceof HashSet);

        // Verify independence: adding an element to the new set must not affect the original CompactSet
        newSet.add("testElement");
        assertFalse("Original CompactSet should not contain the element added to the new set",
                compactSet.contains("testElement"));
        assertEquals("New set should contain exactly one element", 1, newSet.size());
    }
}
