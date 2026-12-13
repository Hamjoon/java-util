package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests the {@code putAll} method of {@link TrackingMap}.
 */
public class TrackingMap_putAll_4_SBDTest {

    @Test
    public void testPutAll() {
        // TrackingMap does not have a no‑arg constructor; use the constructor that
        // accepts an underlying map (a plain HashMap in this case).
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        // Prepare a source map with some entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);

        // Verify that the map is initially empty.
        assertTrue(trackingMap.isEmpty());

        // Put a pre‑existing entry that will be overwritten by putAll.
        trackingMap.put("alpha", 99);
        assertEquals(Integer.valueOf(99), trackingMap.get("alpha"));
        assertEquals(1, trackingMap.size());

        // Execute putAll – this should copy all entries from source,
        // overwriting any existing keys.
        trackingMap.putAll(source);

        // After putAll the map must contain exactly the entries from source.
        assertEquals(2, trackingMap.size());
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));
        assertEquals(Integer.valueOf(2), trackingMap.get("beta"));
        assertTrue(trackingMap.containsKey("alpha"));
        assertTrue(trackingMap.containsKey("beta"));

        // Verify that putAll throws NullPointerException when passed a null map.
        try {
            trackingMap.putAll(null);
            fail("Expected NullPointerException when calling putAll(null)");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
