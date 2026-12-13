package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SealableNavigableSet#containsAll(java.util.Collection)}.
 */
public class SealableNavigableSet_containsAll_7_STest {

    @SuppressWarnings("unchecked")
    @Test
    public void testContainsAll() throws Exception {
        // Create a mutable SealableNavigableSet and populate it.
        // Use a raw type to avoid generic‑constructor inference problems.
        SealableNavigableSet set = new SealableNavigableSet();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // A collection that is fully contained in the set – should return true.
        List<String> subset = Arrays.asList("alpha", "gamma");
        assertTrue("Set should contain all elements of the subset", set.containsAll(subset));

        // A collection that contains an element not present in the set – should return false.
        List<String> notSubset = Arrays.asList("alpha", "delta");
        assertFalse("Set should not contain all elements of the non‑subset", set.containsAll(notSubset));

        // Seal the set (if the implementation provides a seal() method) and verify that containsAll still works.
        try {
            Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException ignored) {
            // The current version of SealableNavigableSet does not expose a seal() method.
            // The test will continue without sealing; the containsAll contract is still verified.
        }

        // After sealing (or if sealing is unavailable), the same subset should still be reported as contained.
        assertTrue("Sealed set should still contain all elements of the subset", set.containsAll(subset));

        // After sealing (or if sealing is unavailable), the same non‑subset should still be reported as not contained.
        assertFalse("Sealed set should still not contain all elements of the non‑subset", set.containsAll(notSubset));
    }
}
