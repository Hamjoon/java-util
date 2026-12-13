package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.Arrays;
import java.util.ArrayList;

public class SealableNavigableSet_tailSet_24_STest {

    @Test
    public void testTailSet() {
        // create a sealable navigable set and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // obtain a tail set view starting at element 3 (inclusive)
        SortedSet<Integer> tail = set.tailSet(3);

        // the tail set should contain exactly 3, 4, 5
        assertEquals(Arrays.asList(3, 4, 5), new ArrayList<>(tail));

        // changes to the original set must be reflected in the tail view
        set.add(6);
        assertTrue(tail.contains(6));

        // adding an element that is less than the fromElement should fail
        try {
            tail.add(2);
            fail("Adding an element less than the fromElement should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // after sealing the set, the tail view must become unmodifiable
        // SealableNavigableSet does not expose a public seal() method directly,
        // but it implements the Sealable interface which provides it.
        ((Sealable) set).seal();

        try {
            tail.add(7);
            fail("Adding to a sealed tail set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
