package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Iterator;

public class MapUtilities_mapOf_9_SBTest {

    @Test
    public void testMapOf() {
        // Create a map with two entries
        Map<String, Integer> map = MapUtilities.mapOf("first", 10, "second", 20);

        // Verify size and contents
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals("Value for key 'first' should be 10", Integer.valueOf(10), map.get("first"));
        assertEquals("Value for key 'second' should be 20", Integer.valueOf(20), map.get("second"));

        // Verify insertion order is preserved (LinkedHashMap semantics)
        Iterator<String> keyIter = map.keySet().iterator();
        assertTrue("First key should be 'first'", keyIter.hasNext());
        assertEquals("first", keyIter.next());
        assertTrue("Second key should be 'second'", keyIter.hasNext());
        assertEquals("second", keyIter.next());
        assertFalse("No more keys should be present", keyIter.hasNext());

        // Verify the map is unmodifiable
        try {
            map.put("third", 30);
            fail("Expected UnsupportedOperationException when attempting to modify the map");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        try {
            map.remove("first");
            fail("Expected UnsupportedOperationException when attempting to remove from the map");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
