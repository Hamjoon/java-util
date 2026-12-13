package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactLinkedSet}.
 * The method is accessed via a simple subclass that exposes it publicly.
 */
public class CompactLinkedSet_getNewSet_1_STest {

    /** Simple subclass that makes the protected method visible for testing. */
    private static class TestableCompactLinkedSet<E> extends CompactLinkedSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a CompactLinkedSet with some elements
        TestableCompactLinkedSet<String> original = new TestableCompactLinkedSet<>();
        original.add("alpha");
        original.add("beta");
        original.add("gamma");

        // Act: obtain a new set via the protected method
        Set<String> newSet = original.exposeGetNewSet();

        // Assert: the returned set is a fresh, empty set
        assertNotNull("getNewSet() should not return null", newSet);
        assertTrue("The new set should be empty", newSet.isEmpty());
        assertEquals("The new set should have size 0", 0, newSet.size());

        // Assert: the concrete type is a LinkedHashSet (the typical implementation used internally)
        assertTrue("The new set should be an instance of LinkedHashSet",
                newSet instanceof LinkedHashSet);

        // Assert: modifications to the new set do NOT affect the original CompactLinkedSet
        newSet.add("delta");
        assertTrue("New set should contain the added element", newSet.contains("delta"));
        assertFalse("Original set must not contain elements added to the new set",
                original.contains("delta"));
        assertEquals("Original set size should remain unchanged", 3, original.size());

        // Also verify that the original set still contains its original elements
        assertTrue(original.contains("alpha"));
        assertTrue(original.contains("beta"));
        assertTrue(original.contains("gamma"));
    }
}
