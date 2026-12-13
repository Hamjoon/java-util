package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#expungeUnused()}.
 */
public class TrackingMap_expungeUnused_16_SDTest {

    @Test
    public void testExpungeUnused() {
        // TrackingMap does not have a no‑arg constructor; it wraps an existing Map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map with several entries.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        map.put("e", 5);

        // Access a subset of the entries using get() and containsKey().
        // These entries should be considered "used".
        assertEquals(Integer.valueOf(1), map.get("a"));          // access via get
        assertTrue(map.containsKey("c"));                       // access via containsKey
        // Do NOT access "b", "d", or "e" – they remain "unused".

        // Verify initial size before expunging.
        assertEquals(5, map.size());

        // Invoke the method under test.
        map.expungeUnused();

        // After expungeUnused, only the accessed entries ("a" and "c") should remain.
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("c"));
        assertFalse(map.containsKey("b"));
        assertFalse(map.containsKey("d"));
        assertFalse(map.containsKey("e"));

        // The values for the remaining entries should be unchanged.
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(3), map.get("c"));
    }
}
