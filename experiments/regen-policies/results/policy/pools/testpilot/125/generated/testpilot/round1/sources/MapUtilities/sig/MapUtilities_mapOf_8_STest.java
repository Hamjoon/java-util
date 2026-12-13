package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Iterator;

public class MapUtilities_mapOf_8_STest {

    @Test
    public void testMapOf() {
        // Normal usage – multiple key/value pairs
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3);
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // Verify insertion order is preserved (LinkedHashMap semantics)
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("a", keyIter.next());
        assertEquals("b", keyIter.next());
        assertEquals("c", keyIter.next());

        // Null keys and values are allowed
        Map<String, Integer> mapWithNulls = MapUtilities.mapOf(null, 5, "x", null);
        assertEquals("Map should contain two entries", 2, mapWithNulls.size());
        assertTrue("Map should contain a null key", mapWithNulls.containsKey(null));
        assertEquals(Integer.valueOf(5), mapWithNulls.get(null));
        assertTrue("Map should contain key \"x\"", mapWithNulls.containsKey("x"));
        assertNull("Value for key \"x\" should be null", mapWithNulls.get("x"));

        // Odd number of arguments should result in IllegalArgumentException
        try {
            MapUtilities.mapOf("onlyKey");
            fail("Expected IllegalArgumentException when an odd number of arguments is supplied");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
