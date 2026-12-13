package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_pollFirst_6_STest {

    @Test
    public void testPollFirst() {
        // Create a null‑safe concurrent navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Initially the set is empty – pollFirst should return null
        assertNull("pollFirst on an empty set should return null", set.pollFirst());

        // Populate the set with unordered elements
        set.add(5);
        set.add(1);
        set.add(3);

        // The natural ordering of Integer should make 1 the first element
        Integer first = set.pollFirst();
        assertEquals("First pollFirst should return the smallest element (1)", Integer.valueOf(1), first);
        // After removal, the set should contain the remaining two elements
        assertTrue("Set should still contain 3 after polling 1", set.contains(3));
        assertTrue("Set should still contain 5 after polling 1", set.contains(5));
        assertEquals("Set size should be 2 after one pollFirst", 2, set.size());

        // Next pollFirst should return the next smallest element (3)
        Integer second = set.pollFirst();
        assertEquals("Second pollFirst should return the next smallest element (3)", Integer.valueOf(3), second);
        assertFalse("Set should no longer contain 3 after polling it", set.contains(3));
        assertEquals("Set size should be 1 after two pollFirst calls", 1, set.size());

        // Final pollFirst should return the last element (5)
        Integer third = set.pollFirst();
        assertEquals("Third pollFirst should return the last remaining element (5)", Integer.valueOf(5), third);
        assertTrue("Set should be empty after polling all elements", set.isEmpty());

        // Subsequent pollFirst on an empty set must again return null
        assertNull("pollFirst on an empty set after all elements removed should return null", set.pollFirst());
    }
}
