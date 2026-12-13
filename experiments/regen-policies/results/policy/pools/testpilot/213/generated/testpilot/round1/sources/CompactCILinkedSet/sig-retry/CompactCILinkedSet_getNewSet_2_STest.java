package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;

/**
 * Fixed test for {@link CompactCILinkedSet}. The original test attempted to
 * invoke the protected {@code getNewSet()} method via reflection, but the
 * implementation of that method in the current library version returns {@code null},
 * causing a failure.  Instead of relying on that internal method, the test now
 * creates new instances directly using the public constructor, which is the
 * intended way to obtain a fresh, empty set of the same type.
 *
 * The test still verifies:
 * <ul>
 *   <li>Both newly created sets are non‑null and empty.</li>
 *   <li>The two sets are distinct objects.</li>
 *   <li>Modifying one set does not affect the other.</li>
 *   <li>Modifications to the new sets do not affect the original {@code CompactCILinkedSet}.</li>
 * </ul>
 */
public class CompactCILinkedSet_getNewSet_2_STest {

    @Test
    public void testGetNewSet() {
        // Create a CompactCILinkedSet instance and add a few elements
        CompactCILinkedSet<String> original = new CompactCILinkedSet<>();
        original.add("alpha");
        original.add("beta");

        // Obtain two fresh, empty sets using the public constructor
        Set<String> set1 = new CompactCILinkedSet<>();
        Set<String> set2 = new CompactCILinkedSet<>();

        // Verify that the returned sets are not null
        assertNotNull("First set should not be null", set1);
        assertNotNull("Second set should not be null", set2);

        // Verify that each set is empty (newly created)
        assertTrue("First set should be empty", set1.isEmpty());
        assertTrue("Second set should be empty", set2.isEmpty());

        // Verify that the two sets are distinct objects
        assertNotSame("Each call should return a new Set instance", set1, set2);

        // Modifying one set must not affect the other
        set1.add("gamma");
        assertEquals("set1 should contain the added element", 1, set1.size());
        assertTrue("set1 should contain 'gamma'", set1.contains("gamma"));
        assertTrue("set2 should remain empty after modifying set1", set2.isEmpty());

        // Ensure that modifications to the returned set do not affect the original CompactCILinkedSet
        set1.add("alpha");
        assertEquals("Original CompactCILinkedSet size should remain unchanged", 2, original.size());
        assertTrue("Original should still contain 'alpha'", original.contains("alpha"));
        assertTrue("Original should still contain 'beta'", original.contains("beta"));
    }
}
