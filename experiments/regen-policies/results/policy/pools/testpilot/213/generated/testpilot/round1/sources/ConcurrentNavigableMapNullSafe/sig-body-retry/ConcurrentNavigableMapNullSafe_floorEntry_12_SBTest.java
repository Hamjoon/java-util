package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorEntry_12_SBTest {

    @Test
    public void testFloorEntry() {
        // Create a null‑safe navigable map backed by a ConcurrentSkipListMap
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<Integer, String>());

        // Populate the map with several entries
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");

        // 1. Exact match – floorEntry should return the entry for the key itself
        Map.Entry<Integer, String> exact = map.floorEntry(20);
        assertNotNull("Exact match should not be null", exact);
        assertEquals(Integer.valueOf(20), exact.getKey());
        assertEquals("twenty", exact.getValue());

        // 2. Non‑existent key – floorEntry should return the greatest key less than the supplied key
        Map.Entry<Integer, String> floor = map.floorEntry(25);
        assertNotNull("Floor entry for 25 should not be null", floor);
        assertEquals(Integer.valueOf(20), floor.getKey());
        assertEquals("twenty", floor.getValue());

        // 3. Key lower than any entry – floorEntry should return null
        assertNull("Floor entry for a key lower than any map entry must be null", map.floorEntry(5));

        // 4. Null key handling – the wrapper should allow a null key and treat it correctly
        map.put(null, "nullValue");
        Map.Entry<Integer, String> nullEntry = map.floorEntry(null);
        assertNotNull("Floor entry for null key should not be null", nullEntry);
        assertNull("Key of the entry should be null", nullEntry.getKey());
        assertEquals("nullValue", nullEntry.getValue());

        // 5. After inserting a null key, a key greater than null should still return the null entry as floor
        Map.Entry<Integer, String> floorAfterNull = map.floorEntry(1);
        assertNotNull("Floor entry for 1 after inserting null key should not be null", floorAfterNull);
        assertNull("Floor entry for 1 should be the null key entry", floorAfterNull.getKey());
        assertEquals("nullValue", floorAfterNull.getValue());
    }
}
