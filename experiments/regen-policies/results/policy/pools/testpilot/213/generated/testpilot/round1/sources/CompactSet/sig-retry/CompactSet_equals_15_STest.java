package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link CompactSet#equals(Object)}.
 */
public class CompactSet_equals_15_STest {

    @Test
    public void testEquals() {
        // Create two CompactSet instances with the same elements but added in different order
        CompactSet<Integer> setA = new CompactSet<>();
        setA.addAll(Arrays.asList(1, 2, 3));

        CompactSet<Integer> setB = new CompactSet<>();
        setB.addAll(Arrays.asList(3, 2, 1));

        // Reflexive
        assertTrue("A set must be equal to itself", setA.equals(setA));

        // Symmetric and order‑independent
        assertTrue("Two CompactSets with the same elements must be equal", setA.equals(setB));
        assertTrue("Equality must be symmetric", setB.equals(setA));

        // Equality with a different Set implementation should be true (CompactSet equals any Set with same elements)
        Set<Integer> javaSet = new HashSet<>(Arrays.asList(1, 2, 3));
        assertTrue("CompactSet should be equal to a different Set implementation with the same elements", setA.equals(javaSet));

        // Null comparison
        assertFalse("CompactSet must not be equal to null", setA.equals(null));

        // Different content
        CompactSet<Integer> setC = new CompactSet<>();
        setC.addAll(Arrays.asList(1, 2, 4)); // note the 4 instead of 3
        assertFalse("CompactSets with different elements must not be equal", setA.equals(setC));

        // Verify that duplicate additions do not affect equality
        CompactSet<Integer> setD = new CompactSet<>();
        setD.addAll(Arrays.asList(1, 2, 3, 3, 2));
        assertTrue("Duplicate elements should be ignored; sets must still be equal", setA.equals(setD));
    }
}
