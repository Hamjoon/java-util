package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the protected getNewSet() method of {@link CompactSet}.
 */
public class CompactSet_getNewSet_8_SBTest {

    /**
     * Subclass that exposes the protected getNewSet() method for testing.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange
        TestCompactSet<String> compactSet = new TestCompactSet<>();

        // Act
        Set<String> newSet1 = compactSet.exposeGetNewSet();
        Set<String> newSet2 = compactSet.exposeGetNewSet();

        // Assert
        // The returned set should not be null
        assertNotNull("getNewSet() returned null", newSet1);
        // It should be a HashSet (the implementation used by CompactSet)
        assertTrue("Returned set is not a HashSet", newSet1 instanceof HashSet);
        // It should be empty initially
        assertTrue("Returned set is not empty", newSet1.isEmpty());

        // The two calls should return distinct Set instances
        assertNotSame("Two calls to getNewSet() returned the same instance", newSet1, newSet2);

        // Adding an element to the returned set should work and not affect the CompactSet itself
        newSet1.add("element");
        assertEquals("Returned set should contain the added element", 1, newSet1.size());
        assertTrue("Returned set should contain the added element", newSet1.contains("element"));
        // The original CompactSet should still be empty
        assertTrue("Original CompactSet should remain empty", compactSet.isEmpty());
    }
}
