package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class CompactCILinkedSet_getNewSet_1_SBDTest {

    /**
     * Subclass that makes the protected {@code getNewSet()} method visible for testing.
     */
    private static class TestCompactCILinkedSet extends CompactCILinkedSet<String> {
        public TestCompactCILinkedSet() {
            super();
        }

        /** Expose the protected method as public for the test. */
        public Set<String> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a test instance of the set
        TestCompactCILinkedSet testSet = new TestCompactCILinkedSet();

        // Act: obtain a new backing set via the protected method
        Set<String> newSet1 = testSet.exposeGetNewSet();

        // Assert: the returned set should be non‑null and initially empty
        assertNotNull("getNewSet() should not return null", newSet1);
        assertTrue("New set should be empty", newSet1.isEmpty());

        // Adding an element should work and increase the size
        newSet1.add("alpha");
        assertEquals("New set should contain exactly one element after add", 1, newSet1.size());
        assertTrue("New set should contain the added element", newSet1.contains("alpha"));

        // Act again: request another new set
        Set<String> newSet2 = testSet.exposeGetNewSet();

        // Assert: a fresh set must be a different instance and also be empty
        assertNotSame("Each call to getNewSet() should return a distinct Set instance", newSet1, newSet2);
        assertTrue("Second new set should also be empty", newSet2.isEmpty());

        // Verify that the second set behaves like a normal Set
        newSet2.add("beta");
        assertEquals("Second new set should contain exactly one element after add", 1, newSet2.size());
        assertTrue("Second new set should contain the added element", newSet2.contains("beta"));
    }
}
