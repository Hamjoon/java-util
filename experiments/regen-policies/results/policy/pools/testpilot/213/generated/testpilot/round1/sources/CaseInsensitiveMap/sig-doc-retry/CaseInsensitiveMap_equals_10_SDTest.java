package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#equals(Object)}.
 */
public class CaseInsensitiveMap_equals_10_SDTest {

    @Test
    public void testEquals() {
        // Same instance – should be true
        CaseInsensitiveMap<String, String> mapA = new CaseInsensitiveMap<>();
        mapA.put("Key", "value1");
        mapA.put("Another", "value2");
        assertTrue("Map should be equal to itself", mapA.equals(mapA));

        // Different instance, same entries with different key case – should be true
        CaseInsensitiveMap<String, String> mapB = new CaseInsensitiveMap<>();
        mapB.put("key", "value1");          // lower‑case key
        mapB.put("another", "value2");      // lower‑case key
        assertTrue("Maps with case‑insensitive matching keys should be equal", mapA.equals(mapB));
        assertTrue("Equality should be symmetric", mapB.equals(mapA));

        // Different values – should be false
        CaseInsensitiveMap<String, String> mapC = new CaseInsensitiveMap<>();
        mapC.put("key", "value1");
        mapC.put("another", "DIFFERENT");
        assertFalse("Maps with different values should not be equal", mapA.equals(mapC));

        // Different key set – should be false
        CaseInsensitiveMap<String, String> mapD = new CaseInsensitiveMap<>();
        mapD.put("key", "value1"); // missing "another"
        assertFalse("Maps with different key sets should not be equal", mapA.equals(mapD));

        // Compare with null – should be false
        assertFalse("Map should not be equal to null", mapA.equals(null));

        // Compare with an object of another type – should be true because
        // CaseInsensitiveMap's equals implementation treats any Map with the same
        // entries (ignoring key case) as equal, regardless of the concrete class.
        Map<String, String> plainMap = new HashMap<>();
        plainMap.put("Key", "value1");
        plainMap.put("Another", "value2");
        assertTrue("Map should be equal to another Map implementation with the same entries", mapA.equals(plainMap));
    }
}
