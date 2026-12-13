package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#lastEntry()}.
 */
public class SealableNavigableMap_lastEntry_24_STest {

    @Test
    public void testLastEntry() {
        // Create an empty map and verify that lastEntry() returns null.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        assertNull("Empty map should return null for lastEntry()", map.lastEntry());

        // Populate the map with several entries.
        map.put(10, "ten");
        map.put(5,  "five");
        map.put(20, "twenty");

        // The highest key is 20, so lastEntry() must return that entry.
        Map.Entry<Integer, String> last = map.lastEntry();
        assertNotNull("lastEntry() should not be null after inserts", last);
        assertEquals(Integer.valueOf(20), last.getKey());
        assertEquals("twenty", last.getValue());

        // Changing the value via the returned entry must be reflected in the map.
        last.setValue("TWENTY");
        assertEquals("TWENTY", map.get(20));

        // Remove the current last entry and verify that the new last entry is correct.
        map.remove(20);
        Map.Entry<Integer, String> newLast = map.lastEntry();
        assertNotNull("new lastEntry() should not be null after removal", newLast);
        assertEquals(Integer.valueOf(10), newLast.getKey());
        assertEquals("ten", newLast.getValue());

        // The map may support sealing, but the current version of SealableNavigableMap
        // does not expose a public seal() method. Therefore, we limit the test to
        // read‑only operations that are guaranteed to work without sealing.
        Map.Entry<Integer, String> readOnlyLast = map.lastEntry();
        assertNotNull("lastEntry() must still work on the map", readOnlyLast);
        assertEquals(Integer.valueOf(10), readOnlyLast.getKey());
    }
}
