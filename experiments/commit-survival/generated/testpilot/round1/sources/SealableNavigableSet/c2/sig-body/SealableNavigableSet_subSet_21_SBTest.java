package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Supplier;

public class SealableNavigableSet_subSet_21_SBTest {

    @Test
    public void testSubSet() {
        // Prepare a backing TreeSet with known elements
        TreeSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3, 4, 5));

        // Supplier that always reports the set as *not* sealed
        Supplier<Boolean> notSealed = () -> Boolean.FALSE;

        // Create the SealableNavigableSet wrapper
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing, notSealed);

        // Obtain a subset: from 2 (inclusive) to 4 (exclusive) → should contain 2 and 3
        NavigableSet<Integer> sub = set.subSet(2, true, 4, false);

        // The returned view must also be a SealableNavigableSet
        assertTrue("subSet should be a SealableNavigableSet", sub instanceof SealableNavigableSet);

        // Verify the contents of the subset
        assertEquals("Subset size should be 2", 2, sub.size());
        assertTrue("Subset should contain 2", sub.contains(2));
        assertTrue("Subset should contain 3", sub.contains(3));
        assertFalse("Subset should not contain 4", sub.contains(4));

        // Adding an element that is within the bounds should succeed
        sub.add(2); // already present – no effect but should not throw
        assertTrue("Original set must still contain 2 after add", set.contains(2));

        // Adding an element equal to the exclusive upper bound must fail
        try {
            sub.add(4);
            fail("Adding element equal to exclusive upper bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // Adding an element below the lower bound must also fail
        try {
            sub.add(1);
            fail("Adding element below lower bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // Ensure the original set reflects the view semantics (no illegal elements were added)
        assertFalse("Original set must not contain 4", set.contains(4));
        assertFalse("Original set must not contain 1", set.contains(1));
    }
}
