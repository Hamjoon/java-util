package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_get_1_STest {

    @Test
    public void testGet() {
        // Prepare a map with some entries
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Existing key should return the associated value
        Integer existing = MapUtilities.get(map, "one", -1);
        assertEquals(Integer.valueOf(1), existing);

        // Missing key should return the supplied default value
        Integer missing = MapUtilities.get(map, "three", -1);
        assertEquals(Integer.valueOf(-1), missing);

        // Null map should also return the default value
        Integer nullMap = MapUtilities.get(null, "any", 42);
        assertEquals(Integer.valueOf(42), nullMap);

        // Map containing a null key should return its value when queried with null
        map.put(null, 99);
        Integer nullKey = MapUtilities.get(map, null, -1);
        assertEquals(Integer.valueOf(99), nullKey);

        // When the default supplied is null, a missing key should result in null
        Integer defaultNull = MapUtilities.get(map, "missing", null);
        assertNull(defaultNull);
    }
}
