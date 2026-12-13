package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_clear_11_SBDUTest {

    @Test
    public void testClear() {
        // Arrange: create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Act: read a couple of keys so they are recorded in the read‑keys set
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that the read‑keys set contains the accessed keys
        assertTrue("Read‑keys should contain 'one'", map.getReadKeys().contains("one"));
        assertTrue("Read‑keys should contain 'two'", map.getReadKeys().contains("two"));
        assertEquals("Read‑keys size should be 2 before clear", 2, map.getReadKeys().size());

        // Act: clear the map
        map.clear();

        // Assert: the map is empty
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Map size should be 0 after clear", 0, map.size());

        // Assert: the read‑keys set has been cleared as well
        assertTrue("Read‑keys should be empty after clear", map.getReadKeys().isEmpty());
    }
}
