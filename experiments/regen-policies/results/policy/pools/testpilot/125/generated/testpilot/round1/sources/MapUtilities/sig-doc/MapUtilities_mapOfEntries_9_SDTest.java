package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.AbstractMap;
import java.util.Map;

public class MapUtilities_mapOfEntries_9_SDTest {

    @Test
    public void testMapOfEntries() {
        // Prepare a var‑args array of Map.Entry objects
        @SuppressWarnings("unchecked")
        Map.Entry<String, Integer>[] entries = new Map.Entry[] {
                new AbstractMap.SimpleEntry<>("a", 1),
                new AbstractMap.SimpleEntry<>("b", 2)
        };

        // Call the method under test
        Map<String, Integer> result = MapUtilities.mapOfEntries(entries);

        // Verify that the map contains exactly the supplied entries
        assertEquals("Map should contain two entries", 2, result.size());
        assertThat(result.entrySet(),
                Matchers.containsInAnyOrder(
                        Matchers.hasEntry("a", 1),
                        Matchers.hasEntry("b", 2)));

        // Verify immutability – any mutating operation must throw UnsupportedOperationException
        try {
            result.put("c", 3);
            fail("Expected UnsupportedOperationException when attempting to modify the immutable map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that a null entry causes NPE
        try {
            MapUtilities.mapOfEntries((Map.Entry<String, Integer>[]) new Map.Entry[] {null});
            fail("Expected NullPointerException for null entry");
        } catch (NullPointerException expected) {
            // expected path
        }

        // Verify that a null key causes NPE
        try {
            Map.Entry<String, Integer> nullKey = new AbstractMap.SimpleEntry<>(null, 1);
            MapUtilities.mapOfEntries(nullKey);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException expected) {
            // expected path
        }

        // Verify that a null value causes NPE
        try {
            Map.Entry<String, Integer> nullValue = new AbstractMap.SimpleEntry<>("x", null);
            MapUtilities.mapOfEntries(nullValue);
            fail("Expected NullPointerException for null value");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
