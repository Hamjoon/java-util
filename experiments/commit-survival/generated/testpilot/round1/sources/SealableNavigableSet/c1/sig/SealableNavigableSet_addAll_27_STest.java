package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableNavigableSet_addAll_27_STest {

    @Test
    public void testAddAll() {
        // Create a SealableNavigableSet backed by a TreeSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());

        // Populate the set with some initial values
        assertTrue(set.add(1));
        assertTrue(set.add(2));

        // Prepare a collection that contains both existing and new elements
        List<Integer> toAdd = Arrays.asList(2, 3, 4);

        // addAll should return true because new elements (3,4) are added
        boolean changed = set.addAll(toAdd);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals("Set should contain four elements after addAll", 4, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3, 4)));

        // Adding an empty collection should return false and not modify the set
        boolean unchanged = set.addAll(Collections.emptyList());
        assertFalse("addAll of an empty collection should report no change", unchanged);
        assertEquals("Set size should remain unchanged after adding empty collection", 4, set.size());

        // Seal the set and verify that further modifications are prohibited
        set.seal();
        try {
            set.addAll(Collections.singleton(5));
            fail("Expected IllegalStateException when calling addAll on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
