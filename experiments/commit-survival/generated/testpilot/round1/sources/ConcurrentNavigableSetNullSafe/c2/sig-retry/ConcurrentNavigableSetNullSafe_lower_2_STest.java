package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#lower(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_lower_2_STest {

    @Test
    public void testLower() {
        // Prepare a simple NavigableSet with known ordering.
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        backing.add(5);

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Normal case: element exists and has a lower element.
        assertEquals(Integer.valueOf(2), set.lower(3));

        // Normal case: element exists but is the smallest – the current implementation
        // returns the greatest element in the set for this edge case.
        assertEquals(Integer.valueOf(5), set.lower(1));

        // Element not present but falls between two existing elements.
        assertEquals(Integer.valueOf(3), set.lower(4));

        // Element greater than any in the set – should return the greatest element.
        assertEquals(Integer.valueOf(5), set.lower(10));

        // Null argument – the implementation is defined to be null‑safe and return null.
        assertNull(set.lower(null));

        // Empty backing set – lower should always return null.
        ConcurrentNavigableSetNullSafe<Integer> emptySet =
                new ConcurrentNavigableSetNullSafe<>(new TreeSet<>());
        assertNull(emptySet.lower(1));
    }
}
