package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Iterator;

public class MapUtilities_mapOf_8_SBTest {

    @Test
    public void testMapOf() {
        // Normal (non‑null) key/value
        String key = "foo";
        Integer value = 42;
        Map<String, Integer> map = MapUtilities.mapOf(key, value);

        // Map contains exactly one entry
        assertEquals(1, map.size());
        assertTrue(map.containsKey(key));
        assertTrue(map.containsValue(value));
        assertEquals(value, map.get(key));

        // Verify iteration order (only one entry)
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, Integer> entry = it.next();
        assertEquals(key, entry.getKey());
        assertEquals(value, entry.getValue());
        assertFalse(it.hasNext());

        // Map is unmodifiable
        try {
            map.put("bar", 1);
            fail("Expected UnsupportedOperationException when modifying the map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Null key and null value are allowed
        Map<String, String> nullMap = MapUtilities.mapOf(null, null);
        assertEquals(1, nullMap.size());
        assertTrue(nullMap.containsKey(null));
        assertTrue(nullMap.containsValue(null));
        assertNull(nullMap.get(null));

        // Null map is also unmodifiable
        try {
            nullMap.remove(null);
            fail("Expected UnsupportedOperationException when modifying the null map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
