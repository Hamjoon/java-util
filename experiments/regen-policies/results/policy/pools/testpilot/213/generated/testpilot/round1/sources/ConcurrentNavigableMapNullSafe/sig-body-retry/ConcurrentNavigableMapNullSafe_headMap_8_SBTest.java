package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_headMap_8_SBTest {

    @Test
    public void testHeadMap() {
        // ----- set‑up a backing map with a known ordering -----
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // ----- wrap it with the null‑safe implementation -----
        // Explicit type arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // ----- invoke headMap with a non‑null key -----
        ConcurrentNavigableMap<Integer, String> head = safeMap.headMap(2);

        // The view should contain only the entry with key 1 (keys < 2)
        assertEquals("headMap should contain exactly one entry", 1, head.size());
        assertTrue("headMap should contain key 1", head.containsKey(1));
        assertFalse("headMap should not contain key 2", head.containsKey(2));
        assertFalse("headMap should not contain key 3", head.containsKey(3));
        assertEquals("value for key 1 should be 'one'", "one", head.get(1));

        // ----- modifications to the view must be reflected in the original map -----
        head.put(0, "zero");
        assertTrue("original map should now contain key 0", safeMap.containsKey(0));
        assertEquals("value for key 0 should be 'zero'", "zero", safeMap.get(0));

        // ----- ensure that the view is still a live view (removing via original map) -----
        safeMap.remove(1);
        assertFalse("headMap should no longer contain key 1 after removal from original", head.containsKey(1));

        // ----- passing a null key must result in NullPointerException -----
        try {
            safeMap.headMap(null);
            fail("headMap(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
