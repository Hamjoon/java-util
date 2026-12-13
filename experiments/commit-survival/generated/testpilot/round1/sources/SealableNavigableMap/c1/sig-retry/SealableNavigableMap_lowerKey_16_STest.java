package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;

public class SealableNavigableMap_lowerKey_16_STest {

    @Test
    public void testLowerKey() {
        // Arrange: create a mutable SealableNavigableMap backed by an empty TreeMap and populate it
        NavigableMap<Integer, String> backingMap = new TreeMap<>();
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backingMap);
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: lowerKey should return the greatest key strictly less than the given key
        assertEquals(Integer.valueOf(1), map.lowerKey(3));   // exact match, lower is 1
        assertEquals(Integer.valueOf(3), map.lowerKey(4));   // between 3 and 5, lower is 3
        assertNull(map.lowerKey(1));                        // no key lower than the smallest key
        assertNull(map.lowerKey(0));                        // below the smallest key

        // Verify that the map still reports the correct size and contents
        assertEquals(3, map.size());
        assertTrue(map.containsKey(5));
        assertTrue(map.containsValue("three"));
    }
}
