package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

public class ConcurrentNavigableSetNullSafe_pollLast_7_STest {

    @Test
    public void testPollLast() {
        // Prepare a backing NavigableSet with known ordering
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);

        // Wrap it with the null‑safe concurrent navigable set
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // First pollLast should return the highest element (3) and remove it
        Integer firstPoll = set.pollLast();
        assertEquals(Integer.valueOf(3), firstPoll);
        assertFalse(set.contains(3));
        assertEquals(2, set.size());

        // Subsequent calls should continue to return elements in descending order
        assertEquals(Integer.valueOf(2), set.pollLast());
        assertEquals(Integer.valueOf(1), set.pollLast());

        // After all elements are removed, pollLast must return null (null‑safe behavior)
        assertNull(set.pollLast());
        assertTrue(set.isEmpty());
    }
}
