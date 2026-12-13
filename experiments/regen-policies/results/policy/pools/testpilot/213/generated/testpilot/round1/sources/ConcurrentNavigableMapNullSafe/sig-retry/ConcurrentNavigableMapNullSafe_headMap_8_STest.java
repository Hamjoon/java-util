package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_8_STest {

    @Test
    public void testHeadMap() {
        // Set up a real concurrent navigable map with a known ordering.
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(3, "three");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // 1️⃣  Normal usage – keys less than the supplied key should be returned.
        ConcurrentNavigableMap<Integer, String> head = safeMap.headMap(2);
        assertNotNull("headMap should never be null", head);
        assertEquals("headMap should contain exactly one entry", 1, head.size());
        assertTrue("headMap should contain key 1", head.containsKey(1));
        assertFalse("headMap should not contain key 2", head.containsKey(2));
        assertEquals("value for key 1 should be 'one'", "one", head.get(1));

        // 2️⃣  The returned map must be a *view* – changes affect the underlying map.
        head.put(0, "zero");
        assertTrue("underlying map should now contain key 0", backingMap.containsKey(0));
        assertEquals("value for newly added key 0 should be 'zero'",
                "zero", safeMap.get(0));

        // 3️⃣  Null‑key handling – the implementation is null‑safe, so a null argument
        //     should yield an empty map rather than throwing NPE.
        ConcurrentNavigableMap<Integer, String> nullHead = safeMap.headMap(null);
        assertNotNull("headMap(null) should return a non‑null map", nullHead);
        assertTrue("headMap(null) should be empty", nullHead.isEmpty());

        // 4️⃣  Verify that the null‑head map is independent (modifications do not affect the original map).
        nullHead.put(99, "ninety‑nine");
        assertFalse("original map must not contain the key added to the null‑head map",
                backingMap.containsKey(99));
    }
}
