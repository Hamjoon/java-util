package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;

public class MapUtilities_get_1_SBDUTest {

    @Test
    public void testGet() {
        // 1. Key present – value should be returned.
        Map<String, String> map = new HashMap<>();
        map.put("hello", "world");
        String found = MapUtilities.get(map, "hello", "default");
        assertEquals("world", found);

        // 2. Key absent – default should be returned.
        String notFound = MapUtilities.get(map, "missing", "default");
        assertEquals("default", notFound);

        // 3. Key present but value is null – default should be returned.
        map.put("nullKey", null);
        String nullValue = MapUtilities.get(map, "nullKey", "default");
        assertEquals("default", nullValue);

        // 4. Using an Object key that is equal to the map's key type.
        Object keyObj = new String("hello");
        String foundViaObject = MapUtilities.get(map, keyObj, "default");
        assertEquals("world", foundViaObject);

        // 5. Different generic type (Integer) – ensure proper handling.
        Map<Integer, Integer> intMap = new HashMap<>();
        intMap.put(1, 100);
        Integer intFound = MapUtilities.get(intMap, 1, -1);
        assertEquals(Integer.valueOf(100), intFound);
        Integer intMissing = MapUtilities.get(intMap, 2, -1);
        assertEquals(Integer.valueOf(-1), intMissing);
    }
}
