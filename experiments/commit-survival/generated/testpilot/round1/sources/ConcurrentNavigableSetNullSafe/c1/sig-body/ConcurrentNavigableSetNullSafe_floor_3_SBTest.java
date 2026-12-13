package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#floor(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_floor_3_SBTest {

    @Test
    public void testFloor() {
        // Create a backing concurrent navigable set and wrap it with the null‑safe decorator.
        NavigableSet<String> backing = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set with a null element and a few regular strings.
        assertTrue(set.add(null));
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));

        // 1. floor(null) should return null (the null element itself).
        assertNull("floor(null) should be null when null is present", set.floor(null));

        // 2. floor("b") should return the element itself.
        assertEquals("b", set.floor("b"));

        // 3. floor("bb") – element not present – should return the greatest element <= "bb", i.e. "b".
        assertEquals("b", set.floor("bb"));

        // 4. floor("0") – lower than any non‑null element – should return null (the null element is the only candidate).
        assertNull("floor(\"0\") should be null because no element <= \"0\" except null", set.floor("0"));

        // 5. floor("d") – greater than the greatest element – should return the greatest element "c".
        assertEquals("c", set.floor("d"));
    }
}
