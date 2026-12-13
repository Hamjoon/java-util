package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastEntry_19_SBUTest {

    @Test
    public void testLastEntry() {
        // Create a map that supports null keys/values
        ConcurrentNavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // 1. When the map is empty, lastEntry() must return null
        assertNull("lastEntry() should be null for an empty map", map.lastEntry());

        // Populate the map
        map.put(null, 100);   // null key
        map.put("B", null);   // null value
        map.put("A", 1);      // regular entry

        // 2. The last entry should be the one with the null key (as per wrapper semantics)
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull("lastEntry() should not be null after inserts", last);
        assertNull("The key of the last entry should be null", last.getKey());
        assertEquals("The value of the last entry should be 100", Integer.valueOf(100), last.getValue());

        // 3. Verify that the map returns the same value when queried directly with the null key
        assertEquals("Direct get(null) should return the same value as lastEntry()", Integer.valueOf(100), map.get(null));
    }
}
