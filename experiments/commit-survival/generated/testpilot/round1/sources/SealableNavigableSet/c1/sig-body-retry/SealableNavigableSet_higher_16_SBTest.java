package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;

public class SealableNavigableSet_higher_16_SBTest {

    @Test
    public void testHigher() {
        // Arrange: create a backing NavigableSet with known ordering
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 3, 5, 7));
        // Explicitly specify the generic type on the constructor to avoid inference issues
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Act & Assert: higher should return the least element greater than the given element
        assertEquals(Integer.valueOf(3), set.higher(2));   // 3 is the next higher after 2
        assertEquals(Integer.valueOf(5), set.higher(4));   // 5 is the next higher after 4
        assertEquals(Integer.valueOf(7), set.higher(6));   // 7 is the next higher after 6

        // Edge case: when there is no higher element, null should be returned
        assertNull(set.higher(7));                         // 7 is the greatest element
        assertNull(set.higher(Integer.MAX_VALUE));        // beyond the greatest element
    }
}
