package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

public class ConcurrentNavigableMapNullSafe_firstEntry_18_SBUTest {

    @Test
    public void testFirstEntry() {
        // Create a map that supports null keys and values
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // Populate the map
        map.put(null, 100);   // null key
        map.put("B", null);   // null value
        map.put("A", 1);      // regular entry

        // Retrieve the first entry (should be the smallest non‑null key)
        Map.Entry<String, Integer> entry = map.firstEntry();

        // Verify the entry is correct
        assertNotNull("firstEntry should not be null when the map contains entries", entry);
        assertEquals("The first (non‑null) key should be \"A\"", "A", entry.getKey());
        assertEquals("The value for key \"A\" should be 1", Integer.valueOf(1), entry.getValue());
    }
}
