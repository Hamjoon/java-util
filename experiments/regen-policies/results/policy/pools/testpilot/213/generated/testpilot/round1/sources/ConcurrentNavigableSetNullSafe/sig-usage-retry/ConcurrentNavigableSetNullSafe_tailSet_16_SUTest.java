package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafe_tailSet_16_SUTest {

    @Test
    public void testTailSet() {
        // Arrange: create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act: obtain a tail set starting at 5
        SortedSet<Integer> tail = set.tailSet(5);

        // Assert: the tail set must contain 5, 7 and null (null is treated as the greatest element)
        List<Integer> expected = Arrays.asList(5, 7, null);
        assertEquals("Tail set size", expected.size(), tail.size());
        assertEquals("Tail set contents and order", expected, new ArrayList<>(tail));

        // Mutability check: removing an element from the tail set must NOT affect the original set
        assertTrue("Tail set should contain 7 before removal", tail.remove(7));
        assertTrue("Original set should still contain 7 after removal from tail", set.contains(7));
        assertFalse("Tail set should no longer contain 7 after removal", tail.contains(7));

        // Adding an element to the tail set must NOT add it to the original set but be reflected in the view
        assertTrue("Adding 6 to tail set should succeed", tail.add(6));
        assertFalse("Original set should NOT contain 6 after adding to tail", set.contains(6));
        // The new element must appear in the correct sorted position (after 5, before null)
        List<Integer> expectedAfterAdd = Arrays.asList(5, 6, null);
        assertEquals("Tail set contents after adding 6", expectedAfterAdd, new ArrayList<>(tail));

        // Edge case: fromElement greater than any non‑null element should still return a set containing null
        SortedSet<Integer> tailFromHigh = set.tailSet(10);
        assertEquals("Tail set from a high value should contain only null",
                Collections.singletonList(null), new ArrayList<>(tailFromHigh));

        // Edge case: fromElement null should return the whole set (null is the greatest element)
        SortedSet<Integer> tailFromNull = set.tailSet(null);
        List<Integer> fullExpected = Arrays.asList(1, 3, 5, 7, null);
        assertEquals("Tail set from null should contain the whole set", fullExpected, new ArrayList<>(tailFromNull));
    }
}
