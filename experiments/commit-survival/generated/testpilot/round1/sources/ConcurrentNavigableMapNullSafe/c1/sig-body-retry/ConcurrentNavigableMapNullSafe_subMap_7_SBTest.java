package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, Object)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_7_SBTest {

    @Test
    public void testSubMap() {
        // Arrange: create a backing ConcurrentSkipListMap with a known ordering
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");
        backing.put(4, "four");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation.
        // The wrapper class is not generic (or its generic type cannot be inferred),
        // so we instantiate it as a raw type and assign it to a generic interface reference.
        ConcurrentNavigableMap<Integer, String> safeMap = new ConcurrentNavigableMapNullSafe(backing);

        // Act: obtain a sub‑map from key 2 (inclusive) to key 4 (exclusive)
        ConcurrentNavigableMap<Integer, String> sub = safeMap.subMap(2, 4);

        // Assert: the sub‑map should contain exactly the entries for keys 2 and 3
        assertEquals("Sub‑map should contain exactly 2 entries", 2, sub.size());
        assertTrue("Sub‑map should contain key 2", sub.containsKey(2));
        assertTrue("Sub‑map should contain key 3", sub.containsKey(3));
        assertFalse("Sub‑map should not contain key 4 (exclusive upper bound)", sub.containsKey(4));
        assertEquals("Value for key 2 should be 'two'", "two", sub.get(2));
        assertEquals("Value for key 3 should be 'three'", "three", sub.get(3));

        // Verify that modifications to the sub‑map are reflected in the original map
        sub.put(2, "TWO");
        assertEquals("Original map should reflect change made through sub‑map", "TWO", safeMap.get(2));

        // Verify that the sub‑map view respects the bounds after a removal
        sub.remove(3);
        assertFalse("Key 3 should be removed from the sub‑map", sub.containsKey(3));
        assertFalse("Key 3 should also be removed from the original map", safeMap.containsKey(3));
    }
}
