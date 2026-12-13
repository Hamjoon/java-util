package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class CompactCILinkedSet_getNewSet_1_SDTest {

    /**
     * Subclass that makes the protected {@code getNewSet()} method visible for testing.
     */
    private static class TestCompactCILinkedSet extends CompactCILinkedSet<Integer> {
        public Set<Integer> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange – create an instance of the test subclass
        TestCompactCILinkedSet original = new TestCompactCILinkedSet();

        // Act – obtain a new set via the protected method
        Set<Integer> newSet = original.exposeGetNewSet();

        // Assert – the returned set must be non‑null and empty
        assertNotNull("getNewSet() should not return null", newSet);
        assertTrue("The new set must be empty", newSet.isEmpty());

        // The new set must be a distinct object from the original CompactCILinkedSet
        assertNotSame("The new set must not be the same instance as the original set",
                original, newSet);

        // The new set should be mutable – adding an element must increase its size
        newSet.add(42);
        assertEquals("After adding an element, the new set size should be 1", 1, newSet.size());
        assertTrue("The new set must contain the element that was added", newSet.contains(42));

        // Adding to the new set must not affect the original CompactCILinkedSet
        assertFalse("Original set must still be empty after mutating the new set",
                original.contains(42));
        assertEquals("Original set size must remain 0", 0, original.size());

        // Calling exposeGetNewSet() again should produce a fresh, independent set
        Set<Integer> anotherSet = original.exposeGetNewSet();
        assertNotSame("Each call to getNewSet() should return a new instance", newSet, anotherSet);
        assertTrue("The newly created set must also be empty", anotherSet.isEmpty());
    }
}
