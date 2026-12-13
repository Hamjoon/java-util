package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableNavigableSet_pollFirst_32_STest {

    @Test
    public void testPollFirst() {
        // Create a mutable SealableNavigableSet and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(Comparator.naturalOrder());
        assertTrue(set.isEmpty());

        // Add elements in non‑sorted order
        set.add(5);
        set.add(3);
        set.add(9);
        set.add(1);
        assertEquals(4, set.size());

        // pollFirst should return the smallest element and remove it
        Integer first = set.pollFirst();
        assertThat(first, is(1));
        assertEquals(3, set.size());
        assertFalse(set.contains(1));

        // Subsequent pollFirst should continue to return the next smallest
        Integer second = set.pollFirst();
        assertThat(second, is(3));
        assertEquals(2, set.size());

        // Empty the set completely
        set.pollFirst(); // removes 5
        set.pollFirst(); // removes 9
        assertTrue(set.isEmpty());

        // pollFirst on an empty set must return null (no exception)
        assertNull(set.pollFirst());

        // Re‑populate and seal the set
        set.add(42);
        set.add(7);
        ((Sealable) set).seal(); // make the set immutable

        // After sealing, any mutating operation (including pollFirst) must fail
        try {
            set.pollFirst();
            fail("Expected IllegalStateException when calling pollFirst on a sealed set");
        } catch (IllegalStateException e) {
            // expected – verify the message mentions sealing (optional)
            assertThat(e.getMessage(), containsString("sealed"));
        }

        // Ensure the set remains unchanged after the failed operation
        assertEquals(2, set.size());
        assertTrue(set.contains(7));
        assertTrue(set.contains(42));
    }
}
