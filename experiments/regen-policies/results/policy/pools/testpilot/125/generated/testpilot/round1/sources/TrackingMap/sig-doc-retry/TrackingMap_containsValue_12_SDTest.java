package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;

public class TrackingMap_containsValue_12_SDTest {

    @Test
    public void testContainsValue() {
        // Create a fresh TrackingMap instance using a backing HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Empty map should not contain any value
        assertFalse(map.containsValue(1));

        // Populate the map with a few entries
        map.put("one", 1);
        map.put("two", 2);

        // Positive cases – values that are present
        assertTrue(map.containsValue(1));
        assertTrue(map.containsValue(2));

        // Negative case – value that is not present
        assertFalse(map.containsValue(3));

        // Null handling – map can store a null value and should report it
        map.put("nullKey", null);
        assertTrue(map.containsValue(null));

        // Remove an entry and verify the value is no longer reported
        map.remove("one");
        assertFalse(map.containsValue(1));

        // Additional sanity checks using Hamcrest matchers
        assertThat(map.keySet(), Matchers.hasItem("two"));
        assertThat(map.values(), Matchers.hasItem(2));
    }
}
