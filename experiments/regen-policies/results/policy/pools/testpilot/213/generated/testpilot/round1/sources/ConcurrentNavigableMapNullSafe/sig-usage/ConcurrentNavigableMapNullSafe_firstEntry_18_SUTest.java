package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;

public class ConcurrentNavigableMapNullSafe_firstEntry_18_SUTest {

    @Test
    public void testFirstEntry() {
        // Create a map that supports null keys/values and uses natural ordering
        ConcurrentNavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // Populate the map
        map.put(null, 100);   // null key (treated as highest)
        map.put("B", null);   // null value
        map.put("A", 1);      // smallest non‑null key

        // Verify firstEntry returns the entry for key "A"
        ConcurrentNavigableMap.Entry<String, Integer> first = map.firstEntry();
        assertNotNull("firstEntry should not be null when map has entries", first);
        assertEquals("The smallest key should be \"A\"", "A", first.getKey());
        assertEquals("The value for key \"A\" should be 1", Integer.valueOf(1), first.getValue());

        // Clear the map and verify firstEntry returns null on an empty map
        map.clear();
        assertNull("firstEntry should be null when the map is empty", map.firstEntry());
    }
}
