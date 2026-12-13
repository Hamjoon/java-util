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
public class ConcurrentNavigableMapNullSafe_subMap_7_SBTest {

    @Test
    public void testSubMap() {
        // Set up a backing map with natural ordering.
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic types for the constructor to avoid inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap = new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Populate the map.
        safeMap.put(1, "one");
        safeMap.put(2, "two");
        safeMap.put(3, "three");
        safeMap.put(4, "four");

        // Obtain a sub‑map from 1 (inclusive) to 3 (exclusive).
        ConcurrentNavigableMap<Integer, String> sub = safeMap.subMap(1, 3);

        // Verify that the sub‑map contains exactly the expected keys in order.
        assertThat(sub.keySet(), Matchers.contains(1, 2));

        // Verify values are correctly reflected.
        assertEquals("one", sub.get(1));
        assertEquals("two", sub.get(2));
        assertNull(sub.get(3)); // key 3 is exclusive, should be absent.

        // Changes to the sub‑map must be reflected in the original map.
        sub.put(2, "TWO");
        assertEquals("TWO", safeMap.get(2));

        // Changes to the original map must be visible in the sub‑map.
        safeMap.put(1, "ONE");
        assertEquals("ONE", sub.get(1));

        // Null‑key handling: the NullSafe wrapper should not throw NPE but return an empty view.
        ConcurrentNavigableMap<Integer, String> nullFrom = safeMap.subMap(null, 2);
        assertTrue("Sub‑map with null fromKey should be empty", nullFrom.isEmpty());

        ConcurrentNavigableMap<Integer, String> nullTo = safeMap.subMap(2, null);
        assertTrue("Sub‑map with null toKey should be empty", nullTo.isEmpty());

        // Verify that the original map remains unchanged after the null‑key sub‑map calls.
        assertEquals(4, safeMap.size());
    }
}
