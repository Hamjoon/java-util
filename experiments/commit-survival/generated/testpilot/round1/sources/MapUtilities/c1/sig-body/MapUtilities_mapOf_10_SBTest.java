package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class MapUtilities_mapOf_10_SBTest {

    @Test
    public void testMapOf() {
        // Create the map using the utility method
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3);

        // Verify size and contents
        assertEquals("Map should contain exactly three entries", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // Verify iteration order (LinkedHashMap preserves insertion order)
        List<String> keysInOrder = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            keysInOrder.add(entry.getKey());
        }
        assertThat("Keys should be in insertion order", keysInOrder,
                Matchers.contains("a", "b", "c"));

        // Verify that the map is unmodifiable
        try {
            map.put("d", 4);
            fail("Expected UnsupportedOperationException when adding to unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.remove("a");
            fail("Expected UnsupportedOperationException when removing from unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
