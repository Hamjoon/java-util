package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class MapUtilities_get_1_SBDTest {

    @Test
    public void testGet() {
        // String map – key present
        Map<String, String> stringMap = new HashMap<>();
        stringMap.put("a", "valueA");
        String found = MapUtilities.get(stringMap, "a", "default");
        assertEquals("valueA", found);

        // String map – key absent, default returned
        String notFound = MapUtilities.get(stringMap, "b", "default");
        assertEquals("default", notFound);

        // String map – key present but value is null, default returned
        stringMap.put("c", null);
        String nullValue = MapUtilities.get(stringMap, "c", "default");
        assertEquals("default", nullValue);

        // Integer map – verify generic handling works for other types
        Map<Integer, Integer> intMap = new HashMap<>();
        intMap.put(1, 100);
        int intFound = MapUtilities.get(intMap, 1, -1);
        assertEquals(100, intFound);

        // Integer map – missing key returns default
        int intNotFound = MapUtilities.get(intMap, 2, -1);
        assertEquals(-1, intNotFound);
    }
}
