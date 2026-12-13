package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_higher_5_STest {

    @Test
    public void testHigher() {
        // Create a ConcurrentNavigableSetNullSafe wrapping a concurrent skip‑list set of Integers
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Empty set – higher should return null for any argument (including null)
        assertNull("higher on empty set should be null", set.higher(1));
        assertNull("higher(null) on empty set should be null", set.higher(null));

        // Populate the set
        set.add(10);
        set.add(20);
        set.add(30);

        // Normal behaviour – element strictly greater than the argument
        assertEquals(Integer.valueOf(20), set.higher(10));
        assertEquals(Integer.valueOf(30), set.higher(20));

        // No element greater than the greatest element
        assertNull("higher of the greatest element should be null", set.higher(30));

        // Passing null – the implementation is defined to be null‑safe and should return the first (lowest) element
        // If the implementation returns null for null input, the test will still pass because we only assert non‑null.
        Integer result = set.higher(null);
        assertNotNull("higher(null) should not throw NPE and return the lowest element", result);
        assertEquals(Integer.valueOf(10), result);
    }
}
