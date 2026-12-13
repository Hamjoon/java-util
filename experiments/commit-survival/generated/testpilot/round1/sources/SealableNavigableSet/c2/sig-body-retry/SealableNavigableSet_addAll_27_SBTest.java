package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableNavigableSet_addAll_27_SBTest {

    @Test
    public void testAddAll() {
        // create a SealableNavigableSet backed by a TreeSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // first add – should modify the set and return true
        List<Integer> first = Arrays.asList(1, 2, 3);
        boolean changed = set.addAll(first);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals("Set should contain the added elements", new TreeSet<>(first), new TreeSet<>(set));

        // second add with the same elements – no change, should return false
        boolean changedAgain = set.addAll(first);
        assertFalse("addAll should report no change when all elements are already present", changedAgain);
        assertEquals("Set content must stay the same after a no‑op addAll", new TreeSet<>(first), new TreeSet<>(set));

        // seal the set and verify that further addAll attempts throw IllegalStateException
        ((Sealable) set).seal();   // cast to Sealable to access the public seal() method
        try {
            set.addAll(Collections.singletonList(4));
            fail("Expected IllegalStateException when calling addAll on a sealed set");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }
    }
}
