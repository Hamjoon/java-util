package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.AbstractMap;
import java.util.AbstractMap.SimpleEntry;

public class MapUtilities_mapOfEntries_9_STest {

    @Test
    public void testMapOfEntries() {
        // Prepare a varargs array of Map.Entry objects, including a duplicate key to test overriding.
        @SuppressWarnings("unchecked")
        Map.Entry<String, Integer>[] entries = new Map.Entry[] {
                new SimpleEntry<>("alpha", 1),
                new SimpleEntry<>("beta", 2),
                new SimpleEntry<>("alpha", 3) // duplicate key, later value should win
        };

        // Call the method under test.
        Map<String, Integer> result = MapUtilities.mapOfEntries(entries);

        // Verify that the map contains the expected number of distinct keys.
        assertEquals("Map should contain 2 distinct keys", 2, result.size());

        // Verify that the values correspond to the last entry for each key.
        assertEquals("Value for key 'alpha' should be the last one (3)", Integer.valueOf(3), result.get("alpha"));
        assertEquals("Value for key 'beta' should be 2", Integer.valueOf(2), result.get("beta"));

        // Verify that the map is mutable (i.e., we can put a new entry).
        result.put("gamma", 4);
        assertEquals("After adding a new entry, size should be 3", 3, result.size());
        assertEquals("New entry should be retrievable", Integer.valueOf(4), result.get("gamma"));

        // Verify that an empty varargs array yields an empty map.
        Map<String, Integer> emptyResult = MapUtilities.mapOfEntries(new Map.Entry[0]);
        assertTrue("Empty input should produce an empty map", emptyResult.isEmpty());
    }
}
