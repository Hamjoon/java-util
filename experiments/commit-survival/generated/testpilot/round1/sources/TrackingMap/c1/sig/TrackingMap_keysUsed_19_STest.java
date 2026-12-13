package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#keysUsed()}.
 */
public class TrackingMap_keysUsed_19_STest {

    @Test
    public void testKeysUsed() {
        // Create a TrackingMap that wraps a regular HashMap
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        // Populate the map – puts should NOT be considered "used" keys
        trackingMap.put("alpha", 1);
        trackingMap.put("beta", 2);
        trackingMap.put("gamma", 3);

        // Access a subset of the keys
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));          // get counts as usage
        assertTrue(trackingMap.containsKey("beta"));                         // containsKey counts as usage

        // Verify that only the accessed keys are reported
        Set<String> usedKeys = trackingMap.keysUsed();
        assertThat(usedKeys, Matchers.containsInAnyOrder("alpha", "beta"));
        assertFalse("Key 'gamma' should not be reported as used", usedKeys.contains("gamma"));

        // Access another key and verify the set grows
        trackingMap.get("gamma");
        Set<String> usedKeysAfter = trackingMap.keysUsed();
        assertThat(usedKeysAfter, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
    }
}
