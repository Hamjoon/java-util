package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests the {@code get(Object)} method of {@link TrackingMap}.
 * Verifies that the returned value is correct and that the accessed‑key
 * tracking is updated appropriately.
 */
public class TrackingMap_get_1_SDTest {

    @Test
    public void testGet() {
        // Arrange – create a TrackingMap and populate it with two entries
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        map.put("first", "one");
        map.put("second", "two");

        // No keys should be marked as accessed before any get() calls
        Set<String> accessedBefore = map.getAccessedKeySet();
        assertTrue("Accessed set should be empty initially", accessedBefore.isEmpty());

        // Act – retrieve an existing key
        String value = map.get("first");

        // Assert – the correct value is returned
        assertEquals("The value for key 'first' should be 'one'", "one", value);

        // The accessed set must now contain the retrieved key
        Set<String> accessedAfter = map.getAccessedKeySet();
        assertTrue("Accessed set should contain 'first' after get()", accessedAfter.contains("first"));
        assertFalse("Accessed set should not contain 'second' yet", accessedAfter.contains("second"));

        // The unaccessed set should contain the key that has not been read
        Set<String> unaccessed = map.getUnaccessedKeySet();
        assertTrue("Unaccessed set should contain 'second'", unaccessed.contains("second"));
        assertFalse("Unaccessed set should not contain 'first' after it was accessed", unaccessed.contains("first"));

        // Act – attempt to retrieve a non‑existent key
        String missing = map.get("missing");

        // Assert – null is returned and the missing key is not recorded as accessed
        assertNull("Getting a non‑existent key should return null", missing);
        assertFalse("Accessed set should not contain a key that was never present",
                map.getAccessedKeySet().contains("missing"));
    }
}
