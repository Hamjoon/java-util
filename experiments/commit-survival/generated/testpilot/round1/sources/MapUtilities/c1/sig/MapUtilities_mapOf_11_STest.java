package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapUtilities_mapOf_11_STest {

    @Test
    public void testMapOf() {
        // Create a map with four distinct key/value pairs
        Map<String, Integer> map = MapUtilities.mapOf(
                "first",  1,
                "second", 2,
                "third",  3,
                "fourth", 4);

        // Verify the map contains exactly four entries
        assertEquals("Map should contain 4 entries", 4, map.size());

        // Verify each key maps to the expected value
        assertEquals(Integer.valueOf(1), map.get("first"));
        assertEquals(Integer.valueOf(2), map.get("second"));
        assertEquals(Integer.valueOf(3), map.get("third"));
        assertEquals(Integer.valueOf(4), map.get("fourth"));

        // Verify that the map reports the presence of each key and value
        assertTrue("Map should contain key 'first'", map.containsKey("first"));
        assertTrue("Map should contain value 2", map.containsValue(2));

        // Verify that duplicate keys are handled by the last occurrence winning
        Map<String, Integer> dupMap = MapUtilities.mapOf(
                "dup", 10,
                "dup", 20,
                "dup", 30,
                "dup", 40);
        assertEquals("When duplicate keys are supplied, the last value should win", 
                     Integer.valueOf(40), dupMap.get("dup"));
        assertEquals("Duplicate-key map should still have size 1", 1, dupMap.size());
    }
}
