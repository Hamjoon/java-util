package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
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
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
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

        // Seal the map – read‑only operations must still work.
        map.seal();
        Map.Entry<Integer, String> sealedLast = map.lastEntry();
        assertNotNull("lastEntry() must still work on a sealed map", sealedLast);
        assertEquals(Integer.valueOf(10), sealedLast.getKey());

        // After sealing, attempts to modify the entry should fail.
        try {
            sealedLast.setValue("TEN");
            fail("Modifying an entry of a sealed map should throw an exception");
        } catch (UnsupportedOperationException | IllegalStateException e) {
            // Expected – the map is sealed.
        }
    }
}
