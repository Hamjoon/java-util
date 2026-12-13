package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#pollLast()}.
 */
public class ConcurrentNavigableSetNullSafe_pollLast_7_SBTest {

    @Test
    public void testPollLast() {
        // Create a backing concurrent skip‑list set (does not allow nulls)
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // ---- Scenario 1: pollLast on an empty set returns null ----
        assertNull("pollLast on empty set should return null", set.pollLast());

        // ---- Scenario 2: pollLast returns the highest element (non‑null) ----
        set.add(1);
        set.add(5);
        set.add(3);
        Integer highest = set.pollLast();
        assertEquals("pollLast should return the greatest element", Integer.valueOf(5), highest);
        // After removal the greatest element should now be 3
        assertEquals("Remaining greatest element should be 3", Integer.valueOf(3), set.last());

        // ---- Scenario 3: pollLast correctly unmasks a stored null value ----
        set.clear();               // start fresh
        set.add(null);             // null is masked internally
        assertEquals("Set size should be 1 after adding null", 1, set.size());
        Integer nullResult = set.pollLast();
        assertNull("pollLast should return null for a masked null entry", nullResult);
        assertTrue("Set should be empty after polling the null entry", set.isEmpty());
    }
}
