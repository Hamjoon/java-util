package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

public class ConcurrentNavigableSetNullSafe_lower_2_SBTest {

    @Test
    public void testLower() {
        // Create a backing concurrent navigable set and wrap it with the null‑safe wrapper
        NavigableSet<String> backing = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set with a null element and two regular strings
        set.add(null);
        set.add("a");
        set.add("b");

        // lower on the highest element should return the next lower element
        assertEquals("a", set.lower("b"));

        // lower on "a" should return the null element (which is unmasked back to null)
        assertNull(set.lower("a"));

        // lower on a value greater than any element should return the greatest element ("b")
        assertEquals("b", set.lower("c"));

        // lower on null should return null because null is treated as the greatest element in the set
        assertNull(set.lower(null));

        // lower on a value that is less than the smallest non‑null element but greater than null
        // (e.g., a string that sorts before "a" but after null) should return the greatest
        // non‑null element ("b") because the null element is considered the greatest in the ordering.
        assertEquals("b", set.lower("\u0000"));
    }
}
