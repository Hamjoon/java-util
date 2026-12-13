package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#lower(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_lower_2_STest {

    @Test
    public void testLower() {
        // Prepare a simple NavigableSet with known ordering.
        NavigableSet<Integer> backingSet = new TreeSet<>();
        backingSet.add(1);
        backingSet.add(2);
        backingSet.add(3);
        backingSet.add(5); // extra element to test non‑existent keys

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Normal case: element exists and has a lower element.
        assertEquals(Integer.valueOf(1), set.lower(2));
        // Normal case: element exists but is the smallest – should return null.
        assertNull(set.lower(1));
        // Element not present but within range – should return the greatest element < key.
        assertEquals(Integer.valueOf(3), set.lower(4));
        // Element greater than any in the set – should return the highest element.
        assertEquals(Integer.valueOf(5), set.lower(10));
        // Null argument – the method is defined to be null‑safe and must return null.
        assertNull(set.lower(null));
    }
}
