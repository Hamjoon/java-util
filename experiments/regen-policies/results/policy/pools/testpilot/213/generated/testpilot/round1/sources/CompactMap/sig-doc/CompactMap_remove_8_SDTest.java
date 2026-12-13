package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_remove_8_SDTest {

    @Test
    public void testRemove() {
        // Create a CompactMap and verify its initial state
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Map should start empty", map.isEmpty());
        assertEquals("Initial size should be 0", 0, map.size());

        // Populate the map with a few entries, including a null key (if supported)
        map.put("one", 1);
        map.put("two", 2);
        map.put(null, 0); // CompactMap allows null keys in most implementations
        assertEquals("Size after inserts", 3, map.size());

        // Remove an existing key and verify the returned value and map state
        Integer removedOne = map.remove("one");
        assertEquals("Removed value for key \"one\" should be 1", Integer.valueOf(1), removedOne);
        assertFalse("Key \"one\" should no longer be present", map.containsKey("one"));
        assertEquals("Size after removing \"one\"", 2, map.size());

        // Remove the null key and verify behavior
        Integer removedNull = map.remove(null);
        assertEquals("Removed value for null key should be 0", Integer.valueOf(0), removedNull);
        assertFalse("Null key should no longer be present", map.containsKey(null));
        assertEquals("Size after removing null key", 1, map.size());

        // Attempt to remove a key that does not exist
        Integer missing = map.remove("missing");
        assertNull("Removing a non‑existent key should return null", missing);
        assertEquals("Size should remain unchanged after missing removal", 1, map.size());

        // Verify the remaining entry is still correct
        assertTrue("Key \"two\" should still be present", map.containsKey("two"));
        assertEquals("Value for key \"two\" should be 2", Integer.valueOf(2), map.get("two"));
    }
}
