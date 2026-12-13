package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapOf(Object, Object, Object, Object)}.
 */
public class MapUtilities_mapOf_9_STest {

    @Test
    public void testMapOf() {
        // Create a map with two distinct key/value pairs
        Map<String, Integer> map = MapUtilities.mapOf("first", 10, "second", 20);

        // Basic non‑null check
        assertNotNull("The returned map should not be null", map);

        // Verify size is exactly 2
        assertEquals("Map should contain exactly two entries", 2, map.size());

        // Verify that each key maps to the correct value
        assertEquals("Key 'first' should map to 10", Integer.valueOf(10), map.get("first"));
        assertEquals("Key 'second' should map to 20", Integer.valueOf(20), map.get("second"));

        // Verify that the map contains the expected keys and values using Hamcrest matchers
        assertThat("Map should contain key 'first'", map.keySet(), Matchers.hasItem("first"));
        assertThat("Map should contain key 'second'", map.keySet(), Matchers.hasItem("second"));
        assertThat("Map should contain value 10", map.values(), Matchers.hasItem(10));
        assertThat("Map should contain value 20", map.values(), Matchers.hasItem(20));

        // Verify that the map is immutable – attempting to modify it should throw UnsupportedOperationException
        try {
            map.put("third", 30);
            fail("Expected UnsupportedOperationException when attempting to modify the map returned by mapOf");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
