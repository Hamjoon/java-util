package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#lastEntry()}.
 */
public class SealableNavigableMap_lastEntry_24_SBTest {

    @Test
    public void testLastEntry() {
        // Create a SealableNavigableMap and populate it with unordered keys.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(10, "ten");
        map.put(5,  "five");
        map.put(20, "twenty");
        map.put(15, "fifteen");

        // Verify that lastEntry returns the entry with the highest key (20).
        Map.Entry<Integer, String> last = map.lastEntry();
        assertNotNull("lastEntry() should not return null for a non‑empty map", last);
        assertEquals("The key of the last entry should be the highest key", Integer.valueOf(20), last.getKey());
        assertEquals("The value of the last entry should match the inserted value", "twenty", last.getValue());

        // Seal the map and ensure lastEntry still works (the map becomes read‑only but query operations remain functional).
        map.seal();
        Map.Entry<Integer, String> lastAfterSeal = map.lastEntry();
        assertNotNull("lastEntry() should still work after sealing", lastAfterSeal);
        assertEquals("Sealing must not change the last entry's key", Integer.valueOf(20), lastAfterSeal.getKey());
        assertEquals("Sealing must not change the last entry's value", "twenty", lastAfterSeal.getValue());
    }
}
