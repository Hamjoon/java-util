package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code clear()} method of {@link TrackingMap}.
 */
public class TrackingMap_clear_11_STest {

    @Test
    public void testClear() {
        // Arrange – create a TrackingMap with a backing HashMap and populate it.
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Pre‑condition: map should contain two entries", 2, map.size());

        // Act – clear the map.
        map.clear();

        // Assert – the map is empty.
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Size should be zero after clear()", 0, map.size());

        // Assert – the removed entries are tracked correctly.
        assertThat("Removed keys should contain the original entries",
                map.getRemoved().keySet(),
                Matchers.containsInAnyOrder("one", "two"));

        // Assert – no new additions are recorded after the clear.
        assertTrue("Added entries should be empty after clear()", map.getAdded().isEmpty());

        // Act – clear again (no‑op) and verify that the removed set does not grow.
        map.clear();

        // Assert – removed set remains unchanged.
        assertThat("Removed keys should remain the same after a second clear",
                map.getRemoved().keySet(),
                Matchers.containsInAnyOrder("one", "two"));
    }
}
