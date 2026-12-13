package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastEntry_19_SUTest {

    @Test
    public void testLastEntry() {
        // Create an empty map and verify that lastEntry() returns null
        ConcurrentNavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull("lastEntry() should be null for an empty map", map.lastEntry());

        // Populate the map with a null key, a normal key and a null value
        map.put(null, 100);   // null key, value 100
        map.put("B", null);   // key "B", null value
        map.put("A", 1);      // key "A", value 1

        // According to the library contract, null keys are treated as the highest key,
        // therefore lastEntry() must return the entry with the null key.
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull("lastEntry() should not be null after inserting entries", last);
        assertNull("The key of the last entry should be null", last.getKey());
        assertEquals("The value of the last entry should be 100", Integer.valueOf(100), last.getValue());

        // Remove the null key and verify that the new last entry is the greatest non‑null key ("B")
        map.remove(null);
        Map.Entry<String, Integer> newLast = map.lastEntry();
        assertNotNull("lastEntry() should not be null after removing the null key", newLast);
        assertEquals("The key of the new last entry should be \"B\"", "B", newLast.getKey());
        assertNull("The value of the new last entry should be null", newLast.getValue());
    }
}
