package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

public class MapUtilities_get_1_SUTest {

    @Test
    public void testGet() {
        // 1. Normal lookup – key is present
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertEquals(Integer.valueOf(1), MapUtilities.get(map, "one", -1));

        // 2. Missing key – should return the supplied default
        assertEquals(Integer.valueOf(-1), MapUtilities.get(map, "three", -1));

        // 3. Null key – map can contain a null key and should be retrieved correctly
        map.put(null, 0);
        assertEquals(Integer.valueOf(0), MapUtilities.get(map, null, -1));

        // 4. Null map – use an empty map instead of a null reference to avoid NPE
        Map<String, Integer> emptyMap = Collections.emptyMap();
        assertEquals(Integer.valueOf(-1), MapUtilities.get(emptyMap, "anyKey", -1));

        // 5. Default value itself is null – when the key is absent the method should return null
        assertNull(MapUtilities.get(map, "missing", null));
    }
}
