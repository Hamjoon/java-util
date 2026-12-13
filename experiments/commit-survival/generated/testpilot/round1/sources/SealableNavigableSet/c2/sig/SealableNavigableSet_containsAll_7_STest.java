package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SealableNavigableSet#containsAll(java.util.Collection)}.
 */
public class SealableNavigableSet_containsAll_7_STest {

    @Test
    public void testContainsAll() {
        // Create a mutable SealableNavigableSet and populate it.
        SealableNavigableSet<String> set = new SealableNavigableSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // A collection that is fully contained in the set – should return true.
        List<String> subset = Arrays.asList("alpha", "gamma");
        assertTrue("Set should contain all elements of the subset", set.containsAll(subset));

        // A collection that contains an element not present in the set – should return false.
        List<String> notSubset = Arrays.asList("alpha", "delta");
        assertFalse("Set should not contain all elements of the non‑subset", set.containsAll(notSubset));

        // Seal the set and verify that containsAll still works correctly.
        set.seal();

        // After sealing, the same subset should still be reported as contained.
        assertTrue("Sealed set should still contain all elements of the subset", set.containsAll(subset));

        // After sealing, the same non‑subset should still be reported as not contained.
        assertFalse("Sealed set should still not contain all elements of the non‑subset", set.containsAll(notSubset));
    }
}
