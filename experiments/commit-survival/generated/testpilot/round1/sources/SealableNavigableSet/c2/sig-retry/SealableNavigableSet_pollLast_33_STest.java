package com.cedarsoftware.util;

import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableSet_pollLast_33_STest {

    @Test
    public void testPollLast() {
        // Create a mutable SealableNavigableSet and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        set.add(10);
        set.add(20);
        set.add(30);

        // pollLast should return the highest element and remove it
        Integer last = set.pollLast();
        assertEquals(Integer.valueOf(30), last);
        assertEquals(2, set.size());
        assertFalse(set.contains(30));

        // pollLast on a non‑empty set again
        last = set.pollLast();
        assertEquals(Integer.valueOf(20), last);
        assertEquals(1, set.size());
        assertFalse(set.contains(20));

        // pollLast on a singleton set should leave it empty
        last = set.pollLast();
        assertEquals(Integer.valueOf(10), last);
        assertTrue(set.isEmpty());

        // pollLast on an empty set should return null
        assertNull(set.pollLast());

        // Seal the set and verify that mutating operations now fail
        ((Sealable) set).seal();
        try {
            set.pollLast();
            fail("Expected IllegalStateException after sealing the set");
        } catch (IllegalStateException expected) {
            // expected exception – the set is sealed and cannot be mutated
        }
    }
}
