package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_subMap_4_SBTest {

    @Test
    public void testSubMap() {
        // Create a natural‑order map (no null support) and wrap it with the null‑safe wrapper.
        ConcurrentNavigableMap<Integer, String> internal = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic types to avoid diamond‑operator inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<Integer, String>(internal, null);

        // Populate the map, including a null key – the wrapper masks the null.
        map.put(null, "null");
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");

        // 1) Sub‑map from 1 (inclusive) to 3 (exclusive) → should contain keys 1 and 2.
        ConcurrentNavigableMap<Integer, String> sub1 = map.subMap(1, true, 3, false);
        assertEquals("sub‑map size", 2, sub1.size());
        assertTrue("contains key 1", sub1.containsKey(1));
        assertTrue("contains key 2", sub1.containsKey(2));
        assertFalse("does not contain key 3", sub1.containsKey(3));
        assertEquals("value for 1", "one", sub1.get(1));
        assertEquals("value for 2", "two", sub1.get(2));

        // Verify that the sub‑map is also a null‑safe wrapper.
        assertTrue("sub‑map is instance of ConcurrentNavigableMapNullSafe",
                sub1 instanceof ConcurrentNavigableMapNullSafe);

        // 2) Sub‑map from null (inclusive) to 2 (inclusive) → should contain null,1,2.
        ConcurrentNavigableMap<Integer, String> sub2 = map.subMap(null, true, 2, true);
        assertEquals("sub‑map size with null", 3, sub2.size());
        assertTrue("contains null key", sub2.containsKey(null));
        assertTrue("contains key 1", sub2.containsKey(1));
        assertTrue("contains key 2", sub2.containsKey(2));
        assertEquals("value for null", "null", sub2.get(null));
        assertEquals("value for 1", "one", sub2.get(1));
        assertEquals("value for 2", "two", sub2.get(2));

        // 3) Mutate the sub‑map and ensure the change is reflected in the original map.
        sub2.put(2, "TWO");
        assertEquals("updated value visible in original map", "TWO", map.get(2));
        sub2.remove(1);
        assertFalse("removed key 1 no longer in original map", map.containsKey(1));

        // 4) Edge case: fromKey == toKey with both inclusive → should contain exactly that key.
        ConcurrentNavigableMap<Integer, String> sub3 = map.subMap(4, true, 4, true);
        assertEquals("single‑element sub‑map size", 1, sub3.size());
        assertTrue("contains key 4", sub3.containsKey(4));
        assertEquals("value for 4", "four", sub3.get(4));
    }
}
