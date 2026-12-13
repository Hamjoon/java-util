package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#last()}.
 */
public class ConcurrentNavigableSetNullSafe_last_18_STest {

    @Test
    public void testLast() {
        // Create a backing concurrent navigable set
        NavigableSet<Integer> backing = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Verify that an empty set returns null for last()
        assertNull("last() should return null when the set is empty", set.last());

        // Populate the set with a few values
        set.add(10);
        set.add(5);
        set.add(20);
        set.add(15);

        // The highest value (20) should be returned
        assertEquals("last() should return the greatest element", Integer.valueOf(20), set.last());

        // Remove the greatest element and verify the new last()
        set.remove(20);
        assertEquals("last() should now return the next greatest element", Integer.valueOf(15), set.last());

        // Clear the set and ensure last() again returns null
        set.clear();
        assertNull("last() should return null after clearing the set", set.last());
    }
}
