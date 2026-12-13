package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#pollLast()}.
 */
public class ConcurrentNavigableSetNullSafe_pollLast_7_STest {

    @Test
    public void testPollLast() {
        // ----- non‑empty set -------------------------------------------------
        ConcurrentSkipListSet<String> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add("a");
        backingSet.add("b");
        backingSet.add("c");

        // The class under test wraps the backing set.
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // pollLast should return the greatest element and remove it from the set.
        String last = wrapper.pollLast();
        assertEquals("c", last);
        assertFalse("Element 'c' should have been removed from the backing set", backingSet.contains("c"));
        assertEquals(2, backingSet.size());

        // ----- empty set -----------------------------------------------------
        // Remove remaining elements so the set becomes empty.
        backingSet.clear();
        assertTrue("Backing set should be empty", backingSet.isEmpty());

        // pollLast on an empty set must return null (null‑safe behaviour).
        assertNull("pollLast on an empty set should return null", wrapper.pollLast());
    }
}
