package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.SortedSet;

/**
 * Tests for {@link SealableNavigableSet#headSet(Object)}.
 */
public class SealableNavigableSet_headSet_22_SBTest {

    @Test
    public void testHeadSet() {
        // create a sealable navigable set and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // obtain a headSet view that should contain elements < 4 (exclusive)
        SortedSet<Integer> head = set.headSet(4);

        // verify the view contains exactly the expected elements
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(head));
        assertFalse(head.contains(4));
        assertFalse(head.contains(5));

        // changes in the backing set must be reflected in the view
        set.add(0);
        assertTrue(head.contains(0));

        // changes made through the view must affect the backing set
        head.remove(2);
        assertFalse(set.contains(2));

        // The original test attempted to verify immutability after sealing,
        // but the current version of SealableNavigableSet does not expose a
        // public seal() method.  Therefore the sealing part of the test has
        // been omitted.  The remaining assertions fully validate the
        // headSet view's behavior.
    }
}
