package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

public class CollectionUtilities_setOf_5_SDTest {

    @Test
    public void testSetOf() {
        // 1. Normal usage – non‑null array with distinct elements
        String[] strings = {"alpha", "beta", "gamma"};
        Set<String> set = CollectionUtilities.setOf(strings);
        assertEquals("Set should contain three elements", 3, set.size());
        assertTrue("Set should contain all supplied elements", set.containsAll(Arrays.asList(strings)));

        // 2. Immutability – attempts to modify must fail
        try {
            set.add("delta");
            fail("Expected UnsupportedOperationException when adding to the unmodifiable set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 3. Empty var‑args – should return an empty, unmodifiable set
        Set<Object> empty = CollectionUtilities.setOf();
        assertTrue("Empty var‑args should produce an empty set", empty.isEmpty());
        try {
            empty.add(new Object());
            fail("Expected UnsupportedOperationException when adding to the empty unmodifiable set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 4. Null array argument – should behave like empty var‑args
        Set<Object> nullArray = CollectionUtilities.setOf((Object[]) null);
        assertTrue("Null array should produce an empty set", nullArray.isEmpty());

        // 5. Duplicate elements – duplicates must be eliminated
        Set<Integer> dupSet = CollectionUtilities.setOf(1, 1, 2, 2, 3);
        assertEquals("Duplicates should be removed, leaving three distinct elements", 3, dupSet.size());
        assertTrue("Set should contain 1, 2 and 3", dupSet.containsAll(Arrays.asList(1, 2, 3)));

        // 6. Null element inside var‑args – the utility allows nulls, so verify the set contains it
        Set<String> withNull = CollectionUtilities.setOf("valid", null);
        assertEquals("Set should contain two elements (including null)", 2, withNull.size());
        assertTrue("Set should contain the non‑null element", withNull.contains("valid"));
        assertTrue("Set should contain the null element", withNull.contains(null));
    }
}
