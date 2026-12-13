package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link SealableNavigableMap#size()}.
 */
public class SealableNavigableMap_size_7_SBTest {

    @Test
    public void testSize() {
        // Create an empty SealableNavigableMap
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();

        // The size of a newly created map should be 0
        assertThat(map.size(), is(0));

        // Add a few entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify that size reflects the number of entries added
        assertThat(map.size(), is(3));

        // Remove an entry and verify size updates accordingly
        map.remove("two");
        assertThat(map.size(), is(2));

        // Clear the map and verify size is back to 0
        map.clear();
        assertThat(map.size(), is(0));
    }
}
