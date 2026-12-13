package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactSet}.
 * A concrete subclass is used to expose the method for testing.
 */
public class CompactSet_getNewSet_21_SBDTest {

    /** Simple subclass that makes {@code getNewSet()} publicly accessible. */
    private static class TestCompactSet<E> extends CompactSet<E> {
        public TestCompactSet() {
            super();
        }

        /** Exposes the protected method for the test. */
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange
        TestCompactSet<Integer> compactSet = new TestCompactSet<>();

        // Act
        Set<Integer> firstSet = compactSet.exposeGetNewSet();
        Set<Integer> secondSet = compactSet.exposeGetNewSet();

        // Assert – basic contract
        assertNotNull("getNewSet() must not return null", firstSet);
        assertTrue("Returned set must be empty initially", firstSet.isEmpty());

        // Mutability
        assertTrue("Returned set must be mutable", firstSet.add(42));
        assertEquals("Set should contain the added element", 1, firstSet.size());
        assertTrue("Set should contain the element that was added", firstSet.contains(42));

        // Type – CompactSet uses a HashSet for the backing set when it grows beyond the compact size
        assertTrue("Returned set should be a HashSet", firstSet instanceof HashSet);

        // Distinct instances
        assertNotSame("Each call to getNewSet() should return a new Set instance", firstSet, secondSet);
        assertTrue("Second set should also be empty", secondSet.isEmpty());
    }
}
