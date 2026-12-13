package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class ConcurrentNavigableMapNullSafe_lastEntry_19_SUTest {

    @Test
    public void testLastEntry() {
        // Create a map with natural ordering that supports null keys/values
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // Populate the map
        map.put(null, 100);   // null key – should be considered the highest key
        map.put("B", null);   // regular key with null value
        map.put("A", 1);      // regular key with non‑null value

        // Verify that lastEntry returns the entry with the null key
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull("lastEntry() should not be null when map has entries", last);
        assertNull("The key of the last entry should be null", last.getKey());
        assertEquals("The value of the null‑key entry should be 100", Integer.valueOf(100), last.getValue());

        // Remove the null key and verify that the new last entry is the greatest non‑null key
        map.remove(null);
        Map.Entry<String, Integer> newLast = map.lastEntry();
        assertNotNull("lastEntry() should not be null after removing null key", newLast);
        assertEquals("The key of the new last entry should be \"B\"", "B", newLast.getKey());
        assertNull("The value of key \"B\" was set to null", newLast.getValue());

        // Clear the map and ensure lastEntry returns null for an empty map
        map.clear();
        assertNull("lastEntry() should return null for an empty map", map.lastEntry());
    }
}
