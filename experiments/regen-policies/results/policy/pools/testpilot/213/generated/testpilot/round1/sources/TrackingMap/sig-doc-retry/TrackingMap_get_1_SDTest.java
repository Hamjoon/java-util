package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests the {@code get(Object)} method of {@link TrackingMap}.
 * The test verifies that the returned value is correct and that the
 * accessed‑key tracking is updated appropriately.
 */
public class TrackingMap_get_1_SDTest {

    @Test
    public void testGet() {
        // Arrange: create a TrackingMap that wraps a regular HashMap and populate it with two entries.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<String, Integer>());
        map.put("alpha", 10);
        map.put("beta", 20);

        // Pre‑condition: no keys have been accessed yet.
        Set<String> accessedBefore = map.getAccessedKeySet();
        assertTrue("Accessed set should be empty before any get()", accessedBefore.isEmpty());

        // Act: retrieve the value for the key "alpha".
        Integer value = map.get("alpha");

        // Assert: the correct value is returned.
        assertEquals("The value returned by get() should match the stored value",
                     Integer.valueOf(10), value);

        // Assert: the key "alpha" is now marked as accessed.
        Set<String> accessedAfter = map.getAccessedKeySet();
        assertThat("The accessed set should contain the retrieved key",
                   accessedAfter, Matchers.hasItem("alpha"));
        assertThat("The accessed set should not contain keys that were not retrieved",
                   accessedAfter, Matchers.not(Matchers.hasItem("beta")));

        // Act: request a non‑existent key.
        Integer missing = map.get("gamma");

        // Assert: null is returned for a missing key.
        assertNull("Getting a non‑existent key should return null", missing);

        // Assert: the missing key is NOT recorded as accessed.
        Set<String> accessedFinal = map.getAccessedKeySet();
        assertThat("The accessed set should still not contain the missing key",
                   accessedFinal, Matchers.not(Matchers.hasItem("gamma")));
    }
}
