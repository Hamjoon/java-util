package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.AbstractMap;
import java.util.HashMap;

/**
 * Tests for {@link MapUtilities#mapOfEntries(java.util.Map.Entry[])}.
 */
public class MapUtilities_mapOfEntries_9_STest {

    @Test
    public void testMapOfEntries() {
        // Prepare a few entries, including a duplicate key to verify that the last entry wins.
        @SuppressWarnings("unchecked")
        Map.Entry<String, Integer>[] entries = new Map.Entry[] {
                new AbstractMap.SimpleEntry<>("one", 1),
                new AbstractMap.SimpleEntry<>("two", 2),
                new AbstractMap.SimpleEntry<>("one", 10)   // duplicate key
        };

        // Call the method under test.
        Map<String, Integer> result = MapUtilities.mapOfEntries(entries);

        // Basic sanity checks.
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two distinct keys", 2, result.size());

        // Verify that the values correspond to the last entry for duplicate keys.
        assertEquals("Value for key 'one' should be the last supplied (10)", Integer.valueOf(10), result.get("one"));
        assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), result.get("two"));

        // The map returned by mapOfEntries may be immutable; create a mutable copy for further testing.
        Map<String, Integer> mutableResult = new HashMap<>(result);

        // Verify that the mutable copy is indeed mutable.
        mutableResult.put("three", 3);
        assertEquals("Map should now contain three entries after a put()", 3, mutableResult.size());
        assertEquals("Value for newly added key 'three' should be 3", Integer.valueOf(3), mutableResult.get("three"));

        // Use Hamcrest to assert that the key set contains exactly the expected keys, in any order.
        assertThat("Key set should contain 'one', 'two', and 'three'",
                mutableResult.keySet(),
                Matchers.containsInAnyOrder("one", "two", "three"));
    }
}
