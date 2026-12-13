package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_7_SDTest {

    @Test
    public void testRemove() {
        // Arrange – create a map with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals(3, map.size());

        // Act – remove an existing key
        Integer removedValue = map.remove("two");

        // Assert – correct value returned and map updated
        assertEquals(Integer.valueOf(2), removedValue);
        assertEquals(2, map.size());
        assertFalse(map.containsKey("two"));
        assertNull(map.get("two"));

        // Ensure other entries are untouched
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Act – attempt to remove a key that is not present
        Integer absentValue = map.remove("four");

        // Assert – null is returned and size is unchanged
        assertNull(absentValue);
        assertEquals(2, map.size());

        // Optional: verify behaviour with a null key (CompactMap may or may not support it)
        try {
            Integer nullRemoved = map.remove(null);
            // If null keys are allowed, the result should be null and size unchanged
            assertNull(nullRemoved);
            assertEquals(2, map.size());
        } catch (NullPointerException ignored) {
            // If null keys are not allowed, the map should remain unchanged
            assertEquals(2, map.size());
        }
    }
}
