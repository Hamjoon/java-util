package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_5_SBTest {

    @Test
    public void testHeadMap() {
        // Create a plain ConcurrentSkipListMap (does NOT allow null keys)
        ConcurrentNavigableMap<Integer, String> internal = new ConcurrentSkipListMap<>();

        // Wrap it with the null‑safe implementation
        // Explicit generic type arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<Integer, String>(internal, null);

        // Populate the map – include a null key via the wrapper (it will be masked internally)
        map.put(null, "null");
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // ----- inclusive = true -----
        ConcurrentNavigableMap<Integer, String> headInc = map.headMap(2, true);
        // The returned map should also be a null‑safe wrapper
        assertTrue("headMap should be an instance of ConcurrentNavigableMapNullSafe",
                headInc instanceof ConcurrentNavigableMapNullSafe);

        // Expected keys: null, 1, 2
        assertEquals("Inclusive headMap size", 3, headInc.size());
        assertTrue("Inclusive headMap contains null key", headInc.containsKey(null));
        assertTrue("Inclusive headMap contains key 1", headInc.containsKey(1));
        assertTrue("Inclusive headMap contains key 2", headInc.containsKey(2));
        assertFalse("Inclusive headMap must not contain key 3", headInc.containsKey(3));

        // Verify values are correct
        assertEquals("null", headInc.get(null));
        assertEquals("one", headInc.get(1));
        assertEquals("two", headInc.get(2));

        // ----- inclusive = false -----
        ConcurrentNavigableMap<Integer, String> headExc = map.headMap(2, false);
        assertTrue("headMap should be an instance of ConcurrentNavigableMapNullSafe",
                headExc instanceof ConcurrentNavigableMapNullSafe);

        // Expected keys: null, 1
        assertEquals("Exclusive headMap size", 2, headExc.size());
        assertTrue("Exclusive headMap contains null key", headExc.containsKey(null));
        assertTrue("Exclusive headMap contains key 1", headExc.containsKey(1));
        assertFalse("Exclusive headMap must not contain key 2", headExc.containsKey(2));
        assertFalse("Exclusive headMap must not contain key 3", headExc.containsKey(3));

        // Verify that modifications to the sub‑map affect the original map
        headExc.put(0, "zero");
        assertTrue("Original map must contain newly added key 0", map.containsKey(0));
        assertEquals("zero", map.get(0));

        // Removing a key via the sub‑map must remove it from the original map as well
        headInc.remove(1);
        assertFalse("Original map must no longer contain key 1 after removal via headMap", map.containsKey(1));
    }
}
