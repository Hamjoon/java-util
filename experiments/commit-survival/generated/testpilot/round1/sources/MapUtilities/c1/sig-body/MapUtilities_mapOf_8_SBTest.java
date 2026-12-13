package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapUtilities_mapOf_8_SBTest {

    @Test
    public void testMapOf() {
        // Create a map with a single entry
        Map<String, Integer> map = MapUtilities.mapOf("one", 1);

        // Verify the map contains exactly one entry with the expected key/value
        assertEquals("Map should contain exactly one entry", 1, map.size());
        assertTrue("Map should contain the key 'one'", map.containsKey("one"));
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), map.get("one"));

        // Verify the map is unmodifiable – any mutating operation should throw
        try {
            map.put("two", 2);
            fail("Expected UnsupportedOperationException when calling put on unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.remove("one");
            fail("Expected UnsupportedOperationException when calling remove on unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that the map preserves insertion order (LinkedHashMap semantics)
        // Since there is only one entry, we just ensure the iterator returns it first.
        String firstKey = map.keySet().iterator().next();
        assertEquals("Insertion order should preserve the single key", "one", firstKey);
    }
}
