package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.NavigableSet;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#navigableKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_navigableKeySet_24_SBTest {

    @Test
    public void testNavigableKeySet() {
        // -----------------------------------------------------------------
        // 1. Set‑up a real ConcurrentNavigableMap and wrap it with the
        //    null‑safe decorator.
        // -----------------------------------------------------------------
        NavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "a");
        backing.put(3, "c");
        backing.put(2, "b");

        // Explicitly specify the generic types to avoid type‑inference issues
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // -----------------------------------------------------------------
        // 2. Obtain the navigable key set and verify its basic contract.
        // -----------------------------------------------------------------
        NavigableSet<Integer> keySet = safeMap.navigableKeySet();

        // size and content
        assertEquals("Key set should contain three elements", 3, keySet.size());
        assertThat(keySet, containsInAnyOrder(1, 2, 3));

        // first / last
        assertEquals(Integer.valueOf(1), keySet.first());
        assertEquals(Integer.valueOf(3), keySet.last());

        // navigation methods
        assertEquals(Integer.valueOf(1), keySet.lower(2));
        assertEquals(Integer.valueOf(2), keySet.floor(2));
        assertEquals(Integer.valueOf(2), keySet.ceiling(2));
        assertEquals(Integer.valueOf(3), keySet.higher(2));

        // -----------------------------------------------------------------
        // 3. Verify that the view is live – changes to the map are reflected
        //    in the key set and vice‑versa.
        // -----------------------------------------------------------------
        // a) Remove via the key set
        assertTrue("Removal via key set must succeed", keySet.remove(2));
        assertFalse("Map must no longer contain key 2", safeMap.containsKey(2));
        assertEquals("Key set size must shrink after removal", 2, keySet.size());

        // b) Add a new entry directly to the map and see it appear in the set
        safeMap.put(4, "d");
        assertTrue("Key set must reflect newly added key", keySet.contains(4));
        assertEquals("Key set size must grow after map insertion", 3, keySet.size());

        // c) Adding via the key set is not supported (mirrors Map.keySet())
        try {
            keySet.add(5);
            fail("keySet.add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // -----------------------------------------------------------------
        // 4. Verify that navigation still works after the mutations above.
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(1), keySet.lower(3));
        assertEquals(Integer.valueOf(3), keySet.floor(3));
        assertEquals(Integer.valueOf(3), keySet.ceiling(3));
        assertEquals(Integer.valueOf(4), keySet.higher(3));
    }
}
