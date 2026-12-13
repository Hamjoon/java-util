package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;

public class SealableNavigableMap_floorEntry_17_SBTest {

    @Test
    public void testFloorEntry() {
        // Create a SealableNavigableMap backed by a TreeMap
        SealableNavigableMap<Integer, String> map =
                new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>());

        // Populate the map with a few entries
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Exact match: floorEntry should return the entry with the same key
        Map.Entry<Integer, String> exact = map.floorEntry(5);
        assertNotNull("Exact match should not be null", exact);
        assertEquals("Exact match key", Integer.valueOf(5), exact.getKey());
        assertEquals("Exact match value", "five", exact.getValue());

        // Lower key: floorEntry should return the greatest key less than the supplied key
        Map.Entry<Integer, String> lower = map.floorEntry(4);
        assertNotNull("Lower key should not be null", lower);
        assertEquals("Lower key result", Integer.valueOf(3), lower.getKey());
        assertEquals("Lower key value", "three", lower.getValue());

        // Below smallest key: floorEntry should return null
        assertNull("No entry should be returned for key below smallest", map.floorEntry(0));
    }
}
