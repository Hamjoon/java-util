package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

public class SealableNavigableSet_pollLast_33_STest {

    @Test
    public void testPollLast() {
        // Create a SealableNavigableSet backed by a TreeSet and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        set.add(10);
        set.add(20);
        set.add(30);

        // pollLast should return the highest element and remove it
        Integer last = set.pollLast();
        assertEquals(Integer.valueOf(30), last);
        assertFalse(set.contains(30));
        assertEquals(2, set.size());

        // Subsequent pollLast should return the next highest element
        Integer secondLast = set.pollLast();
        assertEquals(Integer.valueOf(20), secondLast);
        assertFalse(set.contains(20));
        assertEquals(1, set.size());

        // Seal the set and verify that further modifications are prohibited
        ((Sealable) set).seal();
        try {
            set.pollLast();
            fail("Expected IllegalStateException when calling pollLast on a sealed set");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
        }
    }
}
