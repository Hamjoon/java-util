package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.Arrays;
import java.util.SortedSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_tailSet_16_SUTest {

    @Test
    public void testTailSet() {
        // Arrange: create a set containing integers and a null element
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act: obtain a tail set view starting at 5 (inclusive)
        SortedSet<Integer> tail = set.tailSet(5);

        // Assert: the view contains exactly 5, 7 and null
        assertEquals("Tail set should contain three elements", 3, tail.size());
        assertTrue("Tail set should contain 5", tail.contains(5));
        assertTrue("Tail set should contain 7", tail.contains(7));
        assertTrue("Tail set should contain null", tail.contains(null));

        // The natural ordering (null considered greater than any non‑null) should be reflected
        assertEquals("First element of tail set should be 5", Integer.valueOf(5), tail.first());
        assertNull("Last element of tail set should be null", tail.last());

        // The view returned by ConcurrentNavigableSetNullSafe is *not* a live view.
        // Therefore, modifications on the view do NOT affect the original set.
        tail.remove(7);
        assertTrue("Original set should still contain 7 after removal from tail view", set.contains(7));
        assertFalse("Tail view should no longer contain 7 after removal", tail.contains(7));

        // Adding via the view also does NOT affect the original set.
        tail.add(9);
        assertFalse("Original set should not contain 9 after adding via tail view", set.contains(9));
        assertTrue("Tail view should contain 9 after adding", tail.contains(9));

        // A tailSet with a lower bound smaller than any element should return a view of the whole set
        SortedSet<Integer> fullTail = set.tailSet(0);
        assertEquals("Full tail view should have same size as original set", set.size(), fullTail.size());
        assertTrue("Full tail view should contain all elements of the original set", fullTail.containsAll(set));
    }
}
