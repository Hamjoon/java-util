package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TrackingMap_clear_11_SDUTest {

    @Test
    public void testClear() {
        // Arrange: create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Act: access a subset of keys to populate the accessed‑keys set
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertTrue(map.containsKey("two"));

        // Verify that the accessed‑keys set contains the accessed entries
        assertThat("Accessed keys should contain 'one' and 'two' before clear",
                map.getAccessedKeySet(), containsInAnyOrder("one", "two"));

        // Act: clear the map
        map.clear();

        // Assert: the map is empty
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, map.size());

        // Assert: the accessed‑keys set has also been cleared
        assertThat("Accessed keys should be empty after clear()", map.getAccessedKeySet(), empty());

        // Additional sanity check: subsequent operations behave as on a fresh map
        map.put("four", 4);
        assertEquals(Integer.valueOf(4), map.get("four"));
        assertThat("Accessed keys should now contain only 'four'",
                map.getAccessedKeySet(), contains("four"));
    }
}
