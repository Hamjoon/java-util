package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, Object)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_7_STest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // Set‑up a real ConcurrentNavigableMap and wrap it with the null‑safe
        // implementation.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");
        backing.put(4, "four");

        // Explicit type arguments are required for the wrapper.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // --------------------------------------------------------------------
        // Normal sub‑map: fromKey inclusive, toKey exclusive.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> sub = safeMap.subMap(2, 4);
        // Expected keys are 2 and 3.
        assertThat(sub.keySet(), Matchers.contains(2, 3));
        assertEquals("two", sub.get(2));
        assertEquals("three", sub.get(3));

        // --------------------------------------------------------------------
        // Verify that the sub‑map is a live view – changes are reflected in the
        // original map and vice‑versa.
        // --------------------------------------------------------------------
        sub.remove(2);
        assertFalse(safeMap.containsKey(2));
        assertFalse(sub.containsKey(2));

        safeMap.put(2, "TWO");
        assertEquals("TWO", sub.get(2));

        // --------------------------------------------------------------------
        // Null‑safety: passing a null key should not throw NPE; the contract of
        // ConcurrentNavigableMapNullSafe is to return an empty map when either
        // argument is null.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> nullSub = safeMap.subMap((Integer) null, 3);
        assertTrue(nullSub.isEmpty());

        // --------------------------------------------------------------------
        // Edge case – fromKey greater than toKey should produce an empty map
        // (the underlying ConcurrentSkipListMap throws IllegalArgumentException,
        // but the null‑safe wrapper converts it to an empty map).
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> reversed = safeMap.subMap(4, 2);
        assertTrue(reversed.isEmpty());
    }
}
