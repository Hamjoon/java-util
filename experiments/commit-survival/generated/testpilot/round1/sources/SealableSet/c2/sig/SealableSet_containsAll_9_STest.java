package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SealableSet#containsAll(java.util.Collection)}.
 */
public class SealableSet_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Arrange – create a mutable SealableSet and populate it.
        SealableSet<Integer> set = new SealableSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Act & Assert – normal (un‑sealed) behavior.
        List<Integer> subset = Arrays.asList(1, 2);
        assertTrue("Set should contain all elements of the subset", set.containsAll(subset));

        List<Integer> nonSubset = Arrays.asList(1, 4);
        assertFalse("Set should not contain all elements when one is missing", set.containsAll(nonSubset));

        assertTrue("Set should contain all elements of an empty collection", set.containsAll(Collections.emptyList()));

        // Act & Assert – behavior after sealing (the set becomes immutable but query methods must still work).
        set.seal();   // make the set read‑only
        List<Integer> anotherSubset = Arrays.asList(2, 3);
        assertTrue("Sealed set should still correctly report containment of a subset", set.containsAll(anotherSubset));

        // Act & Assert – null argument must result in NPE (consistent with java.util.Collection contract).
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // expected path – test passes
        }
    }
}
