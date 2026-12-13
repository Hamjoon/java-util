package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class SealableNavigableSet_containsAll_7_STest {

    @Test
    public void testContainsAll() {
        // Create a mutable SealableNavigableSet backed by a TreeSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<Integer>());

        // Populate the set
        set.addAll(Arrays.asList(1, 2, 3));

        // 1. containsAll should return true when all elements are present
        assertTrue("Set should contain all of [1,2]", set.containsAll(Arrays.asList(1, 2)));

        // 2. containsAll should return false when any element is missing
        assertFalse("Set should not contain element 4", set.containsAll(Arrays.asList(1, 4)));

        // 3. containsAll with an empty collection must return true (vacuously true)
        assertTrue("Set should contain all of an empty collection", set.containsAll(Collections.emptyList()));

        // 4. Null argument must throw NullPointerException (consistent with java.util.Collection contract)
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // expected path
        }

        // 5. After sealing the set, containsAll should still work correctly
        // Seal the set via the Sealable interface (the concrete class may not expose seal() directly)
        ((Sealable) set).seal();

        assertTrue("Sealed set should still contain all of [1,2,3]",
                set.containsAll(Arrays.asList(1, 2, 3)));
        assertFalse("Sealed set should still report missing element 5",
                set.containsAll(Arrays.asList(5)));
    }
}
