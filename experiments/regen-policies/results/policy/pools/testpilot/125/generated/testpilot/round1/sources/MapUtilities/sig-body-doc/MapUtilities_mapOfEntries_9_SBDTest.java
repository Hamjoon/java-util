package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.AbstractMap;
import java.util.Collections;

/**
 * Tests for {@link MapUtilities#mapOfEntries(java.util.Map.Entry[])}.
 */
public class MapUtilities_mapOfEntries_9_SBDTest {

    @Test
    public void testMapOfEntries() {
        // Prepare a set of entries in a known order
        @SuppressWarnings("unchecked")
        Map.Entry<String, Integer>[] entries = new Map.Entry[] {
                new AbstractMap.SimpleEntry<>("first", 1),
                new AbstractMap.SimpleEntry<>("second", 2),
                new AbstractMap.SimpleEntry<>("third", 3)
        };

        // Call the method under test
        Map<String, Integer> result = MapUtilities.mapOfEntries(entries);

        // Verify the map contains exactly the supplied entries in the same order
        assertEquals("Map should contain three entries", 3, result.size());
        assertThat("Keys should preserve insertion order",
                result.keySet(),
                Matchers.contains("first", "second", "third"));
        assertEquals(Integer.valueOf(1), result.get("first"));
        assertEquals(Integer.valueOf(2), result.get("second"));
        assertEquals(Integer.valueOf(3), result.get("third"));

        // Verify the map is immutable
        try {
            result.put("fourth", 4);
            fail("Expected UnsupportedOperationException when modifying the returned map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Also verify that attempts to remove entries are prohibited
        try {
            result.remove("first");
            fail("Expected UnsupportedOperationException when removing from the returned map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Ensure the map is indeed unmodifiable via the Collections view
        assertTrue("The map should be reported as unmodifiable",
                Collections.unmodifiableMap(result) == result);
    }
}
