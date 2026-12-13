package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class CompactCIHashSet_getNewSet_1_SBDTest {

    /**
     * Subclass that exposes the protected getNewSet() method for testing.
     */
    private static class TestableCompactCIHashSet extends CompactCIHashSet<String> {
        TestableCompactCIHashSet() {
            super();
        }

        /**
         * Public wrapper around the protected method.
         */
        public Set<String> getNewSetPublic() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange – create an instance of the testable subclass
        TestableCompactCIHashSet ciHashSet = new TestableCompactCIHashSet();

        // Act – obtain a new set via the protected method
        Set<String> newSet = ciHashSet.getNewSetPublic();

        // Assert – the set is non‑null and initially empty
        assertNotNull("getNewSet() should not return null", newSet);
        assertTrue("New set should be empty", newSet.isEmpty());

        // Assert – the set is case‑insensitive (adds "Apple", contains "apple")
        newSet.add("Apple");
        assertTrue("Set should contain case‑insensitive match 'apple'", newSet.contains("apple"));
        assertEquals("Set size should be 1 after adding a single element", 1, newSet.size());

        // Act – request another new set and verify it is a distinct instance and also empty
        Set<String> anotherSet = ciHashSet.getNewSetPublic();

        // Assert – the two sets are different objects
        assertNotSame("Each call to getNewSet() should return a new Set instance", newSet, anotherSet);
        // Assert – the second set is also empty
        assertTrue("Second new set should also be empty", anotherSet.isEmpty());
    }
}
