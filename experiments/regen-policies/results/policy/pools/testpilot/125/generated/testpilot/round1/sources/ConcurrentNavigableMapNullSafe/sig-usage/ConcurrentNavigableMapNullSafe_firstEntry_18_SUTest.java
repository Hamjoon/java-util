package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstEntry_18_SUTest {

    @Test
    public void testFirstEntry() {
        // Create an empty map and verify firstEntry() returns null
        ConcurrentNavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull("firstEntry on an empty map should be null", map.firstEntry());

        // Populate the map with a null key, a null value and a normal entry
        map.put(null, 100);   // null key – should be treated as the greatest key
        map.put("B", null);   // null value – allowed
        map.put("A", 1);      // normal entry – should be the first entry

        // Verify that firstEntry() returns the entry with key "A" and value 1
        Map.Entry<String, Integer> first = map.firstEntry();
        assertNotNull("firstEntry should not be null after inserting entries", first);
        assertEquals("The key of the first entry should be \"A\"", "A", first.getKey());
        assertEquals("The value of the first entry should be 1", Integer.valueOf(1), first.getValue());

        // Remove the current first entry and verify that the next entry becomes the first
        map.remove("A");
        Map.Entry<String, Integer> newFirst = map.firstEntry();
        assertNotNull("firstEntry should still be non‑null after removing the previous first entry", newFirst);
        assertEquals("The new first key should be \"B\"", "B", newFirst.getKey());
        assertNull("The value associated with key \"B\" is null", newFirst.getValue());
    }
}
