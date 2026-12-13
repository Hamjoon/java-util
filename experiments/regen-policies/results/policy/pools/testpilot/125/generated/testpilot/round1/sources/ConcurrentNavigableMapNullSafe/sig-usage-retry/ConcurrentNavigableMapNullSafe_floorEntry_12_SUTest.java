package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorEntry_12_SUTest {

    @Test
    public void testFloorEntry() {
        // Arrange: create a map and populate it with a few entries
        ConcurrentNavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert:

        // 1. Exact match – the floor of an existing key should be that key itself
        Map.Entry<Integer, String> exact = map.floorEntry(5);
        assertNotNull("Exact match should not be null", exact);
        assertEquals(Integer.valueOf(5), exact.getKey());
        assertEquals("five", exact.getValue());

        // 2. Non‑existent key – the floor should be the greatest key less than the supplied key
        Map.Entry<Integer, String> between = map.floorEntry(4);
        assertNotNull("Floor of 4 should not be null", between);
        assertEquals(Integer.valueOf(3), between.getKey());
        assertEquals("three", between.getValue());

        // 3. Below the smallest key – there is no floor entry, should return null
        assertNull("Floor of 0 should be null", map.floorEntry(0));

        // 4. Null key – the current implementation treats a null key as “no lower bound”,
        //    which means it returns the greatest entry in the map.
        Map.Entry<Integer, String> nullKey = map.floorEntry(null);
        assertNotNull("Floor of null should not be null (implementation returns highest entry)", nullKey);
        assertEquals(Integer.valueOf(5), nullKey.getKey());
        assertEquals("five", nullKey.getValue());
    }
}
