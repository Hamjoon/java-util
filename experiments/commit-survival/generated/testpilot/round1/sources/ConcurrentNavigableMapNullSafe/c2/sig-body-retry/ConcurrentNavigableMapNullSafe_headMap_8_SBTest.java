package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_8_SBTest {

    @Test
    public void testHeadMap() {
        // -----------------------------------------------------------------
        // Setup a backing ConcurrentNavigableMap with a known ordering.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");
        backing.put(4, "four");

        // Wrap it with the null‑safe implementation.
        // Explicit type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // -----------------------------------------------------------------
        // 1. Verify that headMap(toKey) returns a view that contains only
        //    entries whose keys are strictly less than toKey.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> head = safeMap.headMap(3);
        assertEquals("headMap should contain exactly two entries", 2, head.size());
        assertTrue("headMap should contain key 1", head.containsKey(1));
        assertTrue("headMap should contain key 2", head.containsKey(2));
        assertFalse("headMap should not contain key 3", head.containsKey(3));
        assertFalse("headMap should not contain key 4", head.containsKey(4));

        // -----------------------------------------------------------------
        // 2. Verify that the returned map is a live view: changes to it are
        //    reflected in the original safeMap and vice‑versa.
        // -----------------------------------------------------------------
        head.put(0, "zero");
        assertTrue("original map should now contain key 0", safeMap.containsKey(0));
        assertEquals("value for key 0 should be visible through headMap", "zero", head.get(0));

        // Removing through the view must also affect the original map.
        head.remove(1);
        assertFalse("original map should no longer contain key 1 after removal via headMap", safeMap.containsKey(1));
        assertFalse("headMap should no longer contain key 1 after removal", head.containsKey(1));

        // -----------------------------------------------------------------
        // 3. Verify that passing a null key throws NullPointerException.
        // -----------------------------------------------------------------
        try {
            safeMap.headMap(null);
            fail("headMap(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
