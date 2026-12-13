package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapOf(Object, Object, Object, Object, Object, Object, Object, Object, Object, Object, Object, Object)}.
 */
public class MapUtilities_mapOf_13_STest {

    @Test
    public void testMapOf() {
        // Build a map with six distinct key/value pairs
        Map<String, Integer> map = MapUtilities.mapOf(
                "one",   1,
                "two",   2,
                "three", 3,
                "four",  4,
                "five",  5,
                "six",   6);

        // Verify the map contains exactly six entries
        assertEquals("Map should contain six entries", 6, map.size());

        // Verify each key maps to the expected value
        assertThat(map, Matchers.allOf(
                Matchers.hasEntry("one",   1),
                Matchers.hasEntry("two",   2),
                Matchers.hasEntry("three", 3),
                Matchers.hasEntry("four",  4),
                Matchers.hasEntry("five",  5),
                Matchers.hasEntry("six",   6)
        ));

        // Verify the map is unmodifiable (MapUtilities.mapOf returns an immutable map)
        try {
            map.put("seven", 7);
            fail("Expected UnsupportedOperationException when attempting to modify the map");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Ensure the map size is still six after the failed modification attempt
        assertEquals("Map size should remain six after failed modification", 6, map.size());
    }
}
