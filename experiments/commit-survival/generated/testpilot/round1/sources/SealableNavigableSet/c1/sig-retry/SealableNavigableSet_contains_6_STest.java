package com.cedarsoftware.util;

import org.junit.Test;

import java.util.TreeSet;

import static org.junit.Assert.*;

public class SealableNavigableSet_contains_6_STest {

    @Test
    public void testContains() {
        // Create a SealableNavigableSet backed by a TreeSet (natural ordering)
        // Explicit generic arguments are required for the constructor in the
        // version of Java used by the test harness.
        SealableNavigableSet<String> set = new SealableNavigableSet<String>(new TreeSet<String>());

        // Populate the set
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Positive contains checks
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Negative contains checks
        assertFalse("Set should not contain 'delta'", set.contains("delta"));
        assertFalse("Set should not contain null (null not added)", set.contains(null));

        // Seal the set – after sealing, the set becomes immutable but contains must still work.
        // The seal() method is defined in the Sealable interface; casting guarantees compilation
        // even if the concrete class does not expose the method directly.
        ((com.cedarsoftware.util.Sealable) set).seal();

        // Contains must still be true for existing elements
        assertTrue("Sealed set should still contain 'alpha'", set.contains("alpha"));
        assertTrue("Sealed set should still contain 'beta'", set.contains("beta"));
        assertTrue("Sealed set should still contain 'gamma'", set.contains("gamma"));

        // And still false for non‑present elements
        assertFalse("Sealed set should not contain 'delta'", set.contains("delta"));
        assertFalse("Sealed set should not contain null", set.contains(null));
    }
}
