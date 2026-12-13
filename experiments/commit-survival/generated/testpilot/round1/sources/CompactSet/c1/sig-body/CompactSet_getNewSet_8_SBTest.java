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
public class CompactSet_getNewSet_8_SBTest {

    /**
     * Simple concrete subclass that makes {@code getNewSet()} visible for testing.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {
        /** expose the protected method */
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange – create a test instance of the subclass
        TestCompactSet<Integer> compactSet = new TestCompactSet<>();

        // Act – obtain two fresh sets via the protected method
        Set<Integer> set1 = compactSet.exposeGetNewSet();
        Set<Integer> set2 = compactSet.exposeGetNewSet();

        // Assert – both sets are non‑null, distinct objects and initially empty
        assertNotNull("First set should not be null", set1);
        assertNotNull("Second set should not be null", set2);
        assertNotSame("Each call should return a new Set instance", set1, set2);
        assertTrue("First set should be empty", set1.isEmpty());
        assertTrue("Second set should be empty", set2.isEmpty());

        // Assert – the concrete implementation is a HashSet (as documented)
        assertTrue("Implementation should be a HashSet", set1 instanceof HashSet);
        assertTrue("Implementation should be a HashSet", set2 instanceof HashSet);

        // Additional behaviour – adding elements works as expected
        set1.add(42);
        set1.add(7);
        assertEquals("Set should contain exactly two elements after adds", 2, set1.size());
        assertTrue("Set should contain the added element 42", set1.contains(42));
        assertTrue("Set should contain the added element 7", set1.contains(7));

        // Ensure the second set is still independent and empty
        assertTrue("Second set must remain empty", set2.isEmpty());
    }
}
