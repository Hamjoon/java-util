package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_get_1_SBDUTest {

    @Test
    public void testGet() {
        // Integer map – normal value
        Map<String, Integer> intMap = new HashMap<>();
        intMap.put("one", 1);
        assertEquals(Integer.valueOf(1), MapUtilities.get(intMap, "one", 99));

        // Integer map – missing key returns default
        assertEquals(Integer.valueOf(99), MapUtilities.get(intMap, "two", 99));

        // Integer map – explicit null value returns default
        intMap.put("nullKey", null);
        assertEquals(Integer.valueOf(99), MapUtilities.get(intMap, "nullKey", 99));

        // String map – default is a distinct object reference
        Map<String, String> strMap = new HashMap<>();
        strMap.put("greeting", "hello");
        String defaultStr = "default";
        assertEquals("hello", MapUtilities.get(strMap, "greeting", defaultStr));

        // Missing key returns the exact default instance (reference equality)
        assertSame(defaultStr, MapUtilities.get(strMap, "farewell", defaultStr));

        // Null value returns the default instance
        strMap.put("empty", null);
        assertSame(defaultStr, MapUtilities.get(strMap, "empty", defaultStr));
    }
}
