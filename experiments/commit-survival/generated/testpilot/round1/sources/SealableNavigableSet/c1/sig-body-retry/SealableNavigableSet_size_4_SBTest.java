package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;

public class SealableNavigableSet_size_4_SBTest {

    @Test
    public void testSize() {
        // Create a backing NavigableSet
        NavigableSet<Integer> backing = new TreeSet<>();
        // Wrap it with SealableNavigableSet (explicit generic type to avoid inference issue)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Initially the set should be empty
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add distinct elements
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals("Set should contain 3 distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        set.add(2);
        assertEquals("Adding a duplicate should not affect size", 3, set.size());

        // Remove an element and verify size decreases
        set.remove(1);
        assertEquals("After removal size should be 2", 2, set.size());
    }
}
