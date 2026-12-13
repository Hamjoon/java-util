package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_size_1_STest {

    @Test
    public void testSize() {
        // Create an empty CompactMap and verify its initial size
        CompactMap<String, Integer> map = new CompactMap<>();
        assertThat("Initial size should be 0", map.size(), Matchers.is(0));

        // Add three entries and verify the size updates correctly
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertThat("Size after adding three entries should be 3", map.size(), Matchers.is(3));

        // Remove one entry and verify the size decreases
        map.remove("two");
        assertThat("Size after removing one entry should be 2", map.size(), Matchers.is(2));

        // Clear the map and verify the size returns to zero
        map.clear();
        assertThat("Size after clear should be 0", map.size(), Matchers.is(0));
    }
}
