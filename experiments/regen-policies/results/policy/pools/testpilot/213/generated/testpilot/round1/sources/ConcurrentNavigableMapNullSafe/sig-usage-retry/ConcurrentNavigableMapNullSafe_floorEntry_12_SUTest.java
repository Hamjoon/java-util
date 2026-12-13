package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorEntry_12_SUTest {

    @Test
    public void testFloorEntry() {
        // Arrange: create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: key greater than an existing entry but not present
        Map.Entry<Integer, String> entry = map.floorEntry(4);
        assertNotNull("floorEntry(4) should return the greatest key ≤ 4", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("three", entry.getValue());

        // Act & Assert: key exactly matching an existing entry
        entry = map.floorEntry(5);
        assertNotNull("floorEntry(5) should return the entry for key 5", entry);
        assertEquals(Integer.valueOf(5), entry.getKey());
        assertEquals("five", entry.getValue());

        // Act & Assert: key lower than any entry – should return null
        entry = map.floorEntry(0);
        assertNull("floorEntry(0) should return null when no key ≤ 0 exists", entry);

        // Act & Assert: null key – the null‑safe implementation returns the greatest entry
        // (as per the current behavior of ConcurrentNavigableMapNullSafe)
        entry = map.floorEntry(null);
        assertNotNull("floorEntry(null) should safely return the greatest entry", entry);
        assertEquals(Integer.valueOf(5), entry.getKey());
        assertEquals("five", entry.getValue());
    }
}
