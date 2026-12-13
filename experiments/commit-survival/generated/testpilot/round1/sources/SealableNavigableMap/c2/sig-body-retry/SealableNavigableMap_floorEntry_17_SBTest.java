package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;

public class SealableNavigableMap_floorEntry_17_SBTest {

    @Test
    public void testFloorEntry() {
        // Arrange: create a SealableNavigableMap backed by a TreeMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>());
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: exact match – key exists
        Map.Entry<Integer, String> exact = map.floorEntry(3);
        assertNotNull("floorEntry should return an entry when the key exists", exact);
        assertEquals(Integer.valueOf(3), exact.getKey());
        assertEquals("three", exact.getValue());

        // Act & Assert: non‑existent key – should return the greatest key less than the given key
        Map.Entry<Integer, String> lower = map.floorEntry(4);
        assertNotNull("floorEntry should return the greatest key less than the supplied key", lower);
        assertEquals(Integer.valueOf(3), lower.getKey());
        assertEquals("three", lower.getValue());

        // Act & Assert: key lower than any entry – should return null
        Map.Entry<Integer, String> none = map.floorEntry(0);
        assertNull("floorEntry should return null when no keys are less than or equal to the supplied key", none);
    }
}
