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
        // -----------------------------------------------------------------
        // Set‑up a real ConcurrentNavigableMap and wrap it with the null‑safe
        // implementation.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap = new ConcurrentNavigableMapNullSafe<>(backing);

        // Populate the map with a few entries.
        safeMap.put(1, "one");
        safeMap.put(2, "two");
        safeMap.put(3, "three");
        safeMap.put(4, "four");

        // ---------------------------------------------------------------
        // 1. Normal usage – keys less than the supplied toKey should be
        //    present in the returned view.
        // ---------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> head = safeMap.headMap(3);
        assertEquals("headMap should contain exactly two entries", 2, head.size());
        assertTrue("headMap must contain key 1", head.containsKey(1));
        assertTrue("headMap must contain key 2", head.containsKey(2));
        assertFalse("headMap must NOT contain key 3", head.containsKey(3));
        assertFalse("headMap must NOT contain key 4", head.containsKey(4));

        // Verify that the view is live – changes to the sub‑map affect the
        // original map and vice‑versa.
        head.put(0, "zero");
        assertTrue("original map must see the new entry added via headMap", safeMap.containsKey(0));
        assertEquals("zero", safeMap.get(0));

        safeMap.put(5, "five");
        assertFalse("new key 5 is beyond the toKey and must not appear in the head view", head.containsKey(5));

        // ---------------------------------------------------------------
        // 2. Null handling – the null‑safe wrapper should not throw NPE but
        //    return an empty map when the argument is null.
        // ---------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> nullHead = safeMap.headMap(null);
        assertNotNull("headMap(null) must never be null", nullHead);
        assertTrue("headMap(null) should be empty", nullHead.isEmpty());

        // Ensure that the returned map is still a live view (adding via it
        // should affect the underlying map). Adding to an empty view should
        // be a no‑op because the view's range is empty.
        nullHead.put(10, "ten"); // should not affect the underlying map
        assertFalse("underlying map must not contain key added to empty null headMap", safeMap.containsKey(10));
    }
}
