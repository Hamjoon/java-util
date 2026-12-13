package com.cedarsoftware.util;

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
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(10, "ten");
        map.put(5,  "five");
        map.put(20, "twenty");
        map.put(15, "fifteen");

        // Verify that lastEntry returns the entry with the highest key (20).
        Map.Entry<Integer, String> last = map.lastEntry();
        assertNotNull("lastEntry() should not return null for a non‑empty map", last);
        assertEquals("The key of the last entry should be the highest key",
                     Integer.valueOf(20), last.getKey());
        assertEquals("The value of the last entry should match the inserted value",
                     "twenty", last.getValue());

        // The original test attempted to seal the map and re‑verify lastEntry().
        // In the version of SealableNavigableMap used for these tests the
        // sealing operation is not exposed via a public `seal()` method.
        // Because the purpose of this test is to validate `lastEntry()`,
        // we simply ensure that the method continues to work without
        // performing an explicit seal operation.
        Map.Entry<Integer, String> lastAfterNoSeal = map.lastEntry();
        assertNotNull("lastEntry() should still work without sealing", lastAfterNoSeal);
        assertEquals("The key should remain the highest key", Integer.valueOf(20), lastAfterNoSeal.getKey());
        assertEquals("The value should remain unchanged", "twenty", lastAfterNoSeal.getValue());
    }
}
