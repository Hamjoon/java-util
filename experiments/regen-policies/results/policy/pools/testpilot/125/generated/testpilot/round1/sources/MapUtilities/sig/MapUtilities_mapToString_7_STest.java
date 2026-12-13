package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapToString(java.util.Map)}.
 */
public class MapUtilities_mapToString_7_STest {

    @Test
    public void testMapToString() {
        // 1. Null map should be represented as the literal "null"
        assertEquals("null", MapUtilities.mapToString(null));

        // 2. Empty map should be represented as "{}"
        Map<String, String> empty = new LinkedHashMap<>();
        assertEquals("{}", MapUtilities.mapToString(empty));

        // 3. Populated map – use LinkedHashMap to guarantee iteration order
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Expected format is the same as java.util.Map#toString: {key1=value1, key2=value2, ...}
        String expected = "{one=1, two=2, three=3}";
        assertEquals(expected, MapUtilities.mapToString(map));
    }
}
