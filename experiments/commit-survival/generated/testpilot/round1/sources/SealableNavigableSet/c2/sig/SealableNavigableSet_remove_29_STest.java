package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#remove(Object)}.
 */
public class SealableNavigableSet_remove_29_STest {

    @Test
    public void testRemove() {
        // --------------------------------------------------------------------
        // 1. Normal removal when the set is mutable
        // --------------------------------------------------------------------
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(
                new TreeSet<>(Arrays.asList(1, 2, 3)));

        // element is present before removal
        assertTrue(set.contains(2));

        // remove returns true and the element disappears
        boolean removed = set.remove(2);
        assertTrue("remove should return true for an existing element", removed);
        assertFalse("element should no longer be present after removal", set.contains(2));

        // removing a non‑existent element returns false
        assertFalse("remove should return false when the element is absent", set.remove(99));

        // --------------------------------------------------------------------
        // 2. Removal after the set has been sealed (should fail)
        // --------------------------------------------------------------------
        set.seal(); // make the set immutable

        try {
            set.remove(1);
            fail("Expected IllegalStateException when removing from a sealed set");
        } catch (IllegalStateException e) {
            // expected – verify the message contains something indicative
            assertThat(e.getMessage(), Matchers.containsString("sealed"));
        }

        // The set must still contain the element that we attempted to remove
        assertTrue("sealed set must retain its elements", set.contains(1));
    }
}
