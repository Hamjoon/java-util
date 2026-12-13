package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_5_STest {

    @Test
    public void testHeadMap() {
        // Set up a backing map with a known ordering.
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // 1) inclusive = true → keys ≤ 2 should be present.
        ConcurrentNavigableMap<Integer, String> inclusiveMap = safeMap.headMap(2, true);
        assertEquals("Inclusive headMap should contain two entries", 2, inclusiveMap.size());
        assertTrue("Key 1 must be present", inclusiveMap.containsKey(1));
        assertTrue("Key 2 must be present", inclusiveMap.containsKey(2));
        assertFalse("Key 3 must NOT be present", inclusiveMap.containsKey(3));

        // 2) inclusive = false → keys < 2 should be present.
        ConcurrentNavigableMap<Integer, String> exclusiveMap = safeMap.headMap(2, false);
        assertEquals("Exclusive headMap should contain one entry", 1, exclusiveMap.size());
        assertTrue("Key 1 must be present", exclusiveMap.containsKey(1));
        assertFalse("Key 2 must NOT be present", exclusiveMap.containsKey(2));
        assertFalse("Key 3 must NOT be present", exclusiveMap.containsKey(3));

        // 3) null key → should return an empty map (null‑safe behaviour).
        ConcurrentNavigableMap<Integer, String> nullKeyMap = safeMap.headMap(null, true);
        assertNotNull("Result must never be null", nullKeyMap);
        assertTrue("Null key should yield an empty map", nullKeyMap.isEmpty());
    }
}
