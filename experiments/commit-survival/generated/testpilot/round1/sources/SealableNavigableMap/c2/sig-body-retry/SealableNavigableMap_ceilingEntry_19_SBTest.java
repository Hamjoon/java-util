package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;

public class SealableNavigableMap_ceilingEntry_19_SBTest {

    @Test
    public void testCeilingEntry() {
        // Create a SealableNavigableMap backed by a TreeMap and populate it.
        // Explicitly specify the generic types for both the map and the backing TreeMap
        // to avoid type‑inference issues with the constructor.
        SealableNavigableMap<String, Integer> map =
                new SealableNavigableMap<String, Integer>(new TreeMap<String, Integer>());
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // 1. Key that falls between two existing keys – should return the next higher entry.
        Map.Entry<String, Integer> between = map.ceilingEntry("b");
        assertNotNull("Ceiling entry for 'b' should not be null", between);
        assertEquals("c", between.getKey());
        assertEquals(Integer.valueOf(3), between.getValue());

        // 2. Key that exactly matches an existing entry – should return that entry.
        Map.Entry<String, Integer> exact = map.ceilingEntry("c");
        assertNotNull("Ceiling entry for exact key 'c' should not be null", exact);
        assertEquals("c", exact.getKey());
        assertEquals(Integer.valueOf(3), exact.getValue());

        // 3. Key greater than any entry – should return null.
        assertNull("Ceiling entry for a key beyond the map range should be null", map.ceilingEntry("f"));
    }
}
