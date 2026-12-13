package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link MapUtilities#mapOf(Object, Object, Object, Object, Object, Object)}.
 */
public class MapUtilities_mapOf_10_STest {

    @Test
    public void testMapOf() {
        // Create a map with three distinct key/value pairs
        Map<String, Integer> map = MapUtilities.mapOf("first", 1, "second", 2, "third", 3);

        // Basic size and content checks
        assertEquals("Map should contain exactly three entries", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("first"));
        assertEquals(Integer.valueOf(2), map.get("second"));
        assertEquals(Integer.valueOf(3), map.get("third"));

        // Verify that the map preserves insertion order (LinkedHashMap semantics)
        List<String> keysInOrder = new ArrayList<>(map.keySet());
        assertThat("Keys should be in insertion order",
                keysInOrder, Matchers.contains("first", "second", "third"));

        // Verify that values are also in the same order when iterated
        List<Integer> valuesInOrder = new ArrayList<>();
        for (String k : keysInOrder) {
            valuesInOrder.add(map.get(k));
        }
        assertThat("Values should correspond to insertion order",
                valuesInOrder, Matchers.contains(1, 2, 3));

        // Ensure that the map is mutable (if the implementation returns a mutable map)
        // This part is defensive: if the map is immutable, an UnsupportedOperationException will be thrown,
        // which we treat as a failure because the contract of mapOf does not specify immutability.
        try {
            map.put("fourth", 4);
            assertEquals("After adding a fourth entry, size should be 4", 4, map.size());
            assertEquals(Integer.valueOf(4), map.get("fourth"));
        } catch (UnsupportedOperationException e) {
            fail("Returned map should be mutable, but put() threw UnsupportedOperationException");
        }
    }
}
