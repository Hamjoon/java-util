package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.Arrays;

public class SealableNavigableSet_tailSet_24_SBTest {

    @Test
    public void testTailSet() {
        // Create a SealableNavigableSet backed by a TreeSet and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<Integer>());
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Obtain the tailSet view starting from element 3
        SortedSet<Integer> tail = set.tailSet(3);

        // According to the implementation, tailSet(E) delegates to tailSet(E, false)
        // i.e., the fromElement is *exclusive*. Verify that 3 is not present.
        assertFalse("Tail set should be exclusive of the fromElement (3)", tail.contains(3));

        // Verify that the expected higher elements are present
        assertTrue("Tail set should contain 4", tail.contains(4));
        assertTrue("Tail set should contain 5", tail.contains(5));
        assertEquals("Tail set should contain exactly two elements (4 and 5)", 2, tail.size());

        // Verify that the tail set is a live view of the original set:
        // Adding an element to the tail set should reflect in the original set.
        tail.add(6);
        assertTrue("Original set should contain element added via tail set (6)", set.contains(6));
        assertTrue("Tail set should contain the newly added element (6)", tail.contains(6));

        // Removing an element via the tail set should also remove it from the original set.
        tail.remove(4);
        assertFalse("Original set should no longer contain element removed via tail set (4)", set.contains(4));
        assertFalse("Tail set should no longer contain the removed element (4)", tail.contains(4));
    }
}
