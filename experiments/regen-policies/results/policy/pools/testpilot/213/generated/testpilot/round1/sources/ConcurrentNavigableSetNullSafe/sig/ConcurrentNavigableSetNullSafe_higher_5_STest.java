package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#higher(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_higher_5_STest {

    @Test
    public void testHigher() {
        // Create a thread‑safe NavigableSet and wrap it with the null‑safe wrapper.
        NavigableSet<Integer> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add(1);
        backingSet.add(2);
        backingSet.add(3);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Normal case: element present in the set.
        assertEquals(Integer.valueOf(3), set.higher(2));

        // Edge case: element is the greatest element – should return null.
        assertNull(set.higher(3));

        // Element not present but lower than the smallest element – should return the first element.
        assertEquals(Integer.valueOf(1), set.higher(0));

        // Null argument – the implementation is defined to be null‑safe and return null.
        assertNull(set.higher(null));

        // Verify that the original set remains unchanged after the calls.
        assertEquals(3, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
    }
}
