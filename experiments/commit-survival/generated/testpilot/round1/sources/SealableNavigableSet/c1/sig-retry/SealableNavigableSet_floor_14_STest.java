package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#floor(Object)}.
 */
public class SealableNavigableSet_floor_14_STest {

    @Test
    public void testFloor() {
        // Create a mutable SealableNavigableSet backed by a TreeSet.
        // Explicit type arguments are required for the constructor to avoid
        // type‑inference problems on older Java versions.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // Populate the set with a few distinct values.
        set.add(1);
        set.add(3);
        set.add(5);

        // 1. Exact match – the floor of an element that exists should be the element itself.
        assertEquals(Integer.valueOf(3), set.floor(3));

        // 2. Non‑existent element – the floor should be the greatest element less than the argument.
        assertEquals(Integer.valueOf(3), set.floor(4));   // 4 is not present, floor is 3
        assertEquals(Integer.valueOf(1), set.floor(2));   // 2 is not present, floor is 1

        // 3. Below the smallest element – floor should return null.
        assertNull(set.floor(0));

        // 4. After sealing the set, floor must still behave identically.
        set.seal();   // make the set immutable
        assertEquals(Integer.valueOf(5), set.floor(6));   // highest element ≤ 6 is 5
        assertEquals(Integer.valueOf(5), set.floor(5));   // exact match after seal
        assertNull(set.floor(-10));                       // still null for values below the minimum
    }
}
