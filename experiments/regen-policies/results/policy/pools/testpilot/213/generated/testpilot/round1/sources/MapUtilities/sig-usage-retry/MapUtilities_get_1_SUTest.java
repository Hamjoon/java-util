package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Unit tests for {@link MapUtilities#get(Map, Object, Object)}.
 */
public class MapUtilities_get_1_SUTest {

    @Test
    public void testGet() {
        // ----- normal map, key present -----
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);

        Integer resultPresent = MapUtilities.get(map, "one", 99);
        assertEquals("Should return the value associated with the existing key",
                     Integer.valueOf(1), resultPresent);

        // ----- normal map, key absent -----
        Integer resultAbsent = MapUtilities.get(map, "three", 99);
        assertEquals("Should return the supplied default when the key is missing",
                     Integer.valueOf(99), resultAbsent);

        // ----- map contains a null value for the key -----
        map.put("nullKey", null);
        Integer resultNullValue = MapUtilities.get(map, "nullKey", 77);
        // MapUtilities returns the default when the stored value is null,
        // so we expect the default (77) rather than null.
        assertEquals("Should return the default when the map contains a null value for the key",
                     Integer.valueOf(77), resultNullValue);

        // ----- null map reference -----
        Integer resultNullMap = MapUtilities.get(null, "anyKey", 42);
        assertEquals("Should return the default when the map itself is null",
                     Integer.valueOf(42), resultNullMap);
    }
}
