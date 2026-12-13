package com.cedarsoftware.util;

import com.cedarsoftware.util.Sealable;
import org.junit.Test;

import java.util.TreeSet;

import static org.junit.Assert.*;

public class SealableNavigableSet_remove_29_SBTest {

    @Test
    public void testRemove() {
        // ----- 1. Normal (un‑sealed) removal -----
        // Explicit generic arguments are required for the constructor to avoid type‑inference issues.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        // populate the set
        assertTrue(set.add(10));
        assertTrue(set.add(20));
        assertTrue(set.add(30));

        // remove an existing element – should return true and the element disappears
        assertTrue("remove should return true for an existing element", set.remove(20));
        assertFalse("set should no longer contain the removed element", set.contains(20));

        // remove a non‑existing element – should return false
        assertFalse("remove should return false when the element is not present", set.remove(99));

        // ----- 2. Behaviour after the set is sealed -----
        // Seal the set – the concrete API provides a seal() method via the Sealable interface.
        ((Sealable) set).seal();

        // any attempt to modify the set must throw IllegalStateException
        try {
            set.remove(10);
            fail("Expected IllegalStateException when removing from a sealed set");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }
    }
}
