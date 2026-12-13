package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompactMap_size_1_STest {

    @Test
    public void testSize() {
        // Create an empty CompactMap and verify its initial size
        CompactMap<String, Integer> map = new CompactMap<>();
        assertThat(map.size(), is(0));

        // Add entries and verify size increments correctly
        map.put("one", 1);
        assertThat(map.size(), is(1));

        map.put("two", 2);
        map.put("three", 3);
        assertThat(map.size(), is(3));

        // Adding a duplicate key should not change the size
        map.put("two", 22);
        assertThat(map.size(), is(3));

        // Remove a key and verify size decrements
        map.remove("one");
        assertThat(map.size(), is(2));

        // Clear the map and verify size returns to zero
        map.clear();
        assertThat(map.size(), is(0));
    }
}
