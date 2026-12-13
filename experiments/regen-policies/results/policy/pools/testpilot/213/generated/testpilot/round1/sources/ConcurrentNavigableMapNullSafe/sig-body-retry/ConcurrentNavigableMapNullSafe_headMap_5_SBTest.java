package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_headMap_5_SBTest {

    @Test
    public void testHeadMap() {
        // create a backing ConcurrentNavigableMap and wrap it with the null‑safe wrapper
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        // ConcurrentNavigableMapNullSafe is not a generic class, so we use the raw type here
        ConcurrentNavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe(backing, null);

        // populate the map
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // ----- inclusive = true -----
        ConcurrentNavigableMap<Integer, String> headInc = map.headMap(2, true);
        // the view should contain keys 1 and 2
        assertEquals("Inclusive headMap should contain two entries", 2, headInc.size());
        assertTrue("Inclusive headMap must contain key 1", headInc.containsKey(1));
        assertTrue("Inclusive headMap must contain key 2", headInc.containsKey(2));
        assertFalse("Inclusive headMap must not contain key 3", headInc.containsKey(3));

        // ----- inclusive = false -----
        ConcurrentNavigableMap<Integer, String> headExc = map.headMap(2, false);
        // the view should contain only key 1
        assertEquals("Exclusive headMap should contain one entry", 1, headExc.size());
        assertTrue("Exclusive headMap must contain key 1", headExc.containsKey(1));
        assertFalse("Exclusive headMap must not contain key 2", headExc.containsKey(2));

        // ----- verify that the returned view is live (modifications affect the original map) -----
        headInc.remove(1);
        assertFalse("Removal via headMap view must remove the entry from the original map", map.containsKey(1));
        assertEquals("Original map should now have two entries (2 and 3)", 2, map.size());

        // Adding a new entry through the exclusive view should also affect the original map
        headExc.put(0, "zero");
        assertTrue("Insertion via headMap view must be reflected in the original map", map.containsKey(0));
        assertEquals("Value for newly added key must match", "zero", map.get(0));
    }
}
