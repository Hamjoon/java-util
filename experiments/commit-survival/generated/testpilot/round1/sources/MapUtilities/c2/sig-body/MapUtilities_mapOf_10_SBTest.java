package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Iterator;

public class MapUtilities_mapOf_10_SBTest {

    @Test
    public void testMapOf() {
        // basic map creation and content verification
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3);
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // verify iteration order (LinkedHashMap preserves insertion order)
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("a", keyIter.next());
        assertEquals("b", keyIter.next());
        assertEquals("c", keyIter.next());
        assertFalse("No more keys expected", keyIter.hasNext());

        // map must be unmodifiable
        try {
            map.put("d", 4);
            fail("Expected UnsupportedOperationException when modifying the returned map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // null key and null values are allowed by the implementation
        Map<String, Integer> mapWithNulls = MapUtilities.mapOf(null, null, "x", 5, "y", null);
        assertTrue("Map should contain a null key", mapWithNulls.containsKey(null));
        assertNull("Value for null key should be null", mapWithNulls.get(null));
        assertEquals(Integer.valueOf(5), mapWithNulls.get("x"));
        assertNull("Value for key 'y' should be null", mapWithNulls.get("y"));
    }
}
