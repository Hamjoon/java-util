package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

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

        // Act – clear again (no‑op) and verify that the map remains empty.
        map.clear();

        // Assert – map remains empty after the second clear.
        assertTrue("Map should still be empty after second clear()", map.isEmpty());
        assertEquals("Size should still be zero after second clear()", 0, map.size());
    }
}
