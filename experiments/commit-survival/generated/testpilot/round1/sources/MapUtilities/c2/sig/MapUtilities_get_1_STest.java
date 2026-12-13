package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_get_1_STest {

    @Test
    public void testGet() {
        // Prepare a map with known entries
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Existing key – should return the associated value, not the default
        Integer resultExisting = MapUtilities.get(map, "one", 99);
        assertEquals(Integer.valueOf(1), resultExisting);

        // Missing key – should return the supplied default value
        Integer resultMissing = MapUtilities.get(map, "three", 99);
        assertEquals(Integer.valueOf(99), resultMissing);

        // Null default – when key is missing, null should be returned
        Integer resultNullDefault = MapUtilities.get(map, "four", null);
        assertNull(resultNullDefault);

        // Null map – should behave as if the map is empty and return the default
        Integer resultNullMap = MapUtilities.get(null, "anyKey", 42);
        assertEquals(Integer.valueOf(42), resultNullMap);
    }
}
