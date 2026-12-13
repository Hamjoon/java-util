package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

public class CollectionUtilities_setOf_5_SDTest {

    @Test
    public void testSetOf() {
        // ----- Normal usage -----
        String[] items = {"A", "B", "C"};
        Set<String> set = CollectionUtilities.setOf(items);
        // size and contents
        assertEquals("Set should contain exactly 3 elements", 3, set.size());
        assertTrue("Set should contain all supplied items", set.containsAll(Arrays.asList(items)));
        // immutability
        try {
            set.add("D");
            fail("Expected UnsupportedOperationException when adding to the returned set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // ----- Empty array -----
        Set<Object> empty = CollectionUtilities.setOf();
        assertTrue("Empty var‑args should produce an empty set", empty.isEmpty());
        try {
            empty.add(new Object());
            fail("Expected UnsupportedOperationException when adding to the empty set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // ----- Null array argument -----
        Set<Object> nullArray = CollectionUtilities.setOf((Object[]) null);
        assertTrue("Null array should produce an empty set", nullArray.isEmpty());
        try {
            nullArray.add(new Object());
            fail("Expected UnsupportedOperationException when adding to the null‑array set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // ----- Null element inside array -----
        // CollectionUtilities.setOf allows null elements; they should appear in the resulting set.
        Set<String> setWithNull = CollectionUtilities.setOf("X", null, "Y");
        assertEquals("Set should contain three elements (including the null)", 3, setWithNull.size());
        assertTrue("Set should contain the null element", setWithNull.contains(null));
        assertTrue("Set should contain all non‑null supplied items", setWithNull.containsAll(Arrays.asList("X", "Y")));
        // immutability of a set that contains null
        try {
            setWithNull.add("Z");
            fail("Expected UnsupportedOperationException when adding to a set that contains null");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // ----- Duplicate elements (should be deduped) -----
        Set<Integer> dupSet = CollectionUtilities.setOf(1, 2, 2, 3);
        assertEquals("Duplicate values should be collapsed to a single entry", 3, dupSet.size());
        assertTrue(dupSet.containsAll(Arrays.asList(1, 2, 3)));
    }
}
