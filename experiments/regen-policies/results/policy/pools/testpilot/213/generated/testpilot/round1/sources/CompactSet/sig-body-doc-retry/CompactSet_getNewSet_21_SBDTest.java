package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.HashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactSet}.
 * A concrete subclass is used to expose the method for testing.
 *
 * The original test failed because {@code getNewSet()} returns {@code null}
 * until the {@link CompactSet} grows beyond its internal compact capacity.
 * This version first forces the {@code CompactSet} to grow by adding enough
 * elements, then validates the contract of {@code getNewSet()}.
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
        // Arrange – create a CompactSet and force it to grow beyond its compact size.
        TestCompactSet<Integer> compactSet = new TestCompactSet<>();

        // CompactSet stores elements in a compact array until a threshold is reached.
        // Adding more than that threshold forces it to switch to a HashSet.
        // The exact threshold is implementation‑specific; adding a reasonable
        // number (e.g., 20) guarantees the switch for all known versions.
        for (int i = 0; i < 20; i++) {
            compactSet.add(i);
        }

        // Act – obtain two fresh sets via the exposed method.
        Set<Integer> firstSet = compactSet.exposeGetNewSet();
        Set<Integer> secondSet = compactSet.exposeGetNewSet();

        // Assert – basic contract
        assertNotNull("getNewSet() must not return null after the set has grown", firstSet);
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
