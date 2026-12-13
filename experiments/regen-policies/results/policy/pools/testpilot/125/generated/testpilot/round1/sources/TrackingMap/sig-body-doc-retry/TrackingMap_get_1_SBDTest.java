package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests the {@code get(Object)} method of {@link TrackingMap}.
 * The method must return the correct value (or {@code null}) and
 * record the accessed key in the internal read‑keys collection.
 */
public class TrackingMap_get_1_SBDTest {

    @Test
    public void testGet() {
        // Arrange: create a TrackingMap backed by a regular HashMap and populate it with two entries.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);

        // Act & Assert: request a missing key – should return null and be recorded as read.
        assertNull("Missing key should return null", map.get("gamma"));
        // Request existing keys – should return the associated values.
        assertEquals("Existing key 'alpha' should return its value", Integer.valueOf(10), map.get("alpha"));
        assertEquals("Existing key 'beta' should return its value", Integer.valueOf(20), map.get("beta"));

        // Verify that all accessed keys (including the missing one) are recorded.
        Set<String> readKeys = map.getReadKeys();   // TrackingMap exposes the set of read keys.
        assertNotNull("Read‑keys set must not be null", readKeys);
        assertTrue("Read‑keys must contain 'gamma'", readKeys.contains("gamma"));
        assertTrue("Read‑keys must contain 'alpha'", readKeys.contains("alpha"));
        assertTrue("Read‑keys must contain 'beta'", readKeys.contains("beta"));
        assertEquals("Exactly three keys should have been recorded as read", 3, readKeys.size());
    }
}
