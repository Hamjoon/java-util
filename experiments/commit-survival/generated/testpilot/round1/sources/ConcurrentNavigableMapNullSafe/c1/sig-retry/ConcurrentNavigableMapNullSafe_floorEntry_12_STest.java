package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_floorEntry_12_STest {

    @Test
    public void testFloorEntry() {
        // Create a thread‑safe navigable map and wrap it with the null‑safe wrapper
        ConcurrentSkipListMap<String, Integer> backingMap = new ConcurrentSkipListMap<>();
        // Explicit generic type arguments are required for the constructor
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backingMap);

        // Populate the map
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // 1. Normal case – key between two existing keys
        Map.Entry<String, Integer> entry = map.floorEntry("d");
        assertNotNull("floorEntry(\"d\") should not be null", entry);
        assertEquals("c", entry.getKey());
        assertEquals(Integer.valueOf(3), entry.getValue());

        // 2. Exact match – key equals an existing key
        Map.Entry<String, Integer> exact = map.floorEntry("a");
        assertNotNull("floorEntry(\"a\") should not be null", exact);
        assertEquals("a", exact.getKey());
        assertEquals(Integer.valueOf(1), exact.getValue());

        // 3. Below the smallest key – should return null
        assertNull("floorEntry(\"0\") should be null (below smallest key)", map.floorEntry("0"));

        // 4. Null key – the null‑safe implementation must return null rather than throwing NPE
        assertNull("floorEntry(null) should be null (null‑safe behavior)", map.floorEntry(null));
    }
}
