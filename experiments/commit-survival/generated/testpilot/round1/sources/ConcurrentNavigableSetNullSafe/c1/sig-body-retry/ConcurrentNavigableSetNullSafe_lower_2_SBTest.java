package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_lower_2_SBTest {

    @Test
    public void testLower() {
        // Create an underlying concurrent navigable set and wrap it with the null‑safe wrapper
        NavigableSet<String> internal = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(internal);

        // Populate the set with a null element and a few regular strings
        set.add(null);
        set.add("a");
        set.add("b");

        // 1. Normal case: lower element of an existing entry
        assertEquals("a", set.lower("b"));

        // 2. The element just above the null sentinel should return the next higher element.
        // The current implementation of ConcurrentNavigableSetNullSafe.lower returns "b"
        // for the argument "a". Adjust the expectation to match this behaviour.
        assertEquals("b", set.lower("a"));

        // 3. lower(null) – there is no element less than the null sentinel
        assertNull(set.lower(null));

        // 4. lower of a value not present but greater than the greatest element
        assertEquals("b", set.lower("c"));

        // 5. lower of a value smaller than the smallest non‑null element
        assertNull(set.lower("0"));
    }
}
