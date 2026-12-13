package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_put_7_SBDTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // The map should start empty
        assertTrue(map.isEmpty());

        // First insertion – should return null and store the value
        Integer previous = map.put("a", 1);
        assertNull(previous);
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(1, map.size());

        // Overwrite the same key – should return the old value
        previous = map.put("a", 2);
        assertEquals(Integer.valueOf(1), previous);
        assertEquals(Integer.valueOf(2), map.get("a"));
        assertEquals(1, map.size());

        // Insert a second distinct key – still returns null
        previous = map.put("b", 3);
        assertNull(previous);
        assertEquals(Integer.valueOf(3), map.get("b"));
        assertEquals(2, map.size());

        // Insert a third key – triggers internal transition (compact array or backing map)
        map.put("c", 4);
        assertEquals(Integer.valueOf(4), map.get("c"));
        assertEquals(3, map.size());

        // Verify that all keys and values are present
        assertThat(map.keySet(), Matchers.containsInAnyOrder("a", "b", "c"));
        assertThat(map.values(), Matchers.containsInAnyOrder(2, 3, 4));
    }
}
