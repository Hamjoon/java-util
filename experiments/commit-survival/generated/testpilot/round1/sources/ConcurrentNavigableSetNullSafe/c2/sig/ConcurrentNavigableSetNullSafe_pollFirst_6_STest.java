package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#pollFirst()}.
 */
public class ConcurrentNavigableSetNullSafe_pollFirst_6_STest {

    @Test
    public void testPollFirst() {
        // Create an underlying NavigableSet with a known ordering.
        NavigableSet<String> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add("b");
        backingSet.add("a");
        backingSet.add("c");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // pollFirst should return the smallest element according to natural ordering.
        String first = set.pollFirst();
        assertEquals("a", first);
        // The element must have been removed from the set.
        assertFalse(set.contains("a"));
        assertEquals(2, set.size());

        // Subsequent calls continue to return elements in order.
        String second = set.pollFirst();
        assertEquals("b", second);
        assertFalse(set.contains("b"));
        assertEquals(1, set.size());

        String third = set.pollFirst();
        assertEquals("c", third);
        assertFalse(set.contains("c"));
        assertEquals(0, set.size());

        // When the set is empty, pollFirst should return null rather than throwing.
        assertNull(set.pollFirst());
    }
}
