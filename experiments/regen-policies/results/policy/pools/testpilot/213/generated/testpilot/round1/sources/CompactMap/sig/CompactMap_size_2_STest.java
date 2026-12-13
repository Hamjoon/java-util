package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_size_2_STest {

    @Test
    public void testSize() {
        // Create an empty CompactMap and verify its initial size.
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments.
        map.put("one", 1);
        assertEquals("Size after one put", 1, map.size());

        // Add two more entries and verify cumulative size.
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size after three puts", 3, map.size());

        // Overwrite an existing key – size must stay the same.
        map.put("one", 10);
        assertEquals("Size after overwriting existing key", 3, map.size());

        // Remove a key and verify size decrements.
        map.remove("two");
        assertEquals("Size after removing a key", 2, map.size());

        // Clear the map and verify size returns to zero.
        map.clear();
        assertEquals("Size after clear", 0, map.size());

        // Verify that the size reported by the map matches the sizes of its collection views.
        map.put("a", 1);
        map.put("b", 2);
        assertThat(map.keySet().size(), Matchers.is(map.size()));
        assertThat(map.values().size(), Matchers.is(map.size()));
        assertThat(map.entrySet().size(), Matchers.is(map.size()));
    }
}
