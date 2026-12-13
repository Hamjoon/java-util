package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_8_STest {

    @Test
    public void testHeadMap() {
        // ----- set‑up a real concurrent navigable map -----
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(3, "three");

        // ----- wrap it with the null‑safe decorator -----
        // Explicit generic type arguments are required for compilation
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // ----- normal (non‑null) key: should return a view of keys < toKey -----
        ConcurrentNavigableMap<Integer, String> head = safeMap.headMap(2);
        // the view must contain only the entry with key 1
        assertEquals("headMap should contain exactly one entry", 1, head.size());
        assertTrue("headMap should contain key 1", head.containsKey(1));
        assertFalse("headMap should not contain key 2", head.containsKey(2));
        assertEquals("value for key 1 must be 'one'", "one", head.get(1));

        // ----- null key: the implementation is defined to be null‑safe,
        // i.e. it should return an empty map rather than throwing NPE -----
        ConcurrentNavigableMap<Integer, String> nullHead = safeMap.headMap(null);
        assertThat("headMap(null) should be empty", nullHead.entrySet(), Matchers.empty());

        // ----- ensure the returned map is still a live view (optional sanity check) -----
        head.put(0, "zero");
        assertEquals("underlying map should reflect changes made through the view", "zero", backingMap.get(0));
    }
}
