package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 * The method should merge the {@code readKeys} set from the supplied
 * {@code TrackingMap} into the current instance.
 */
public class TrackingMap_informAdditionalUsage_18_SBTest {

    @Test
    public void testInformAdditionalUsage() {
        // Create first TrackingMap and read a key to populate its read‑keys set
        TrackingMap<String, Integer> primary = new TrackingMap<>(new HashMap<>());
        primary.put("alpha", 1);
        primary.get("alpha");               // triggers read‑tracking for "alpha"

        // Verify that the primary map has recorded the read key
        Set<String> primaryReadKeys = primary.getReadKeys();
        assertEquals("Primary map should have exactly one read key", 1, primaryReadKeys.size());
        assertTrue("Primary map should contain key 'alpha' in readKeys", primaryReadKeys.contains("alpha"));

        // Create a second TrackingMap and read a different key
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.put("beta", 2);
        additional.get("beta");               // triggers read‑tracking for "beta"

        // Verify that the additional map has recorded its read key
        Set<String> additionalReadKeys = additional.getReadKeys();
        assertEquals("Additional map should have exactly one read key", 1, additionalReadKeys.size());
        assertTrue("Additional map should contain key 'beta' in readKeys", additionalReadKeys.contains("beta"));

        // Merge the additional usage into the primary map
        primary.informAdditionalUsage(additional);

        // After merging, primary's readKeys should contain both "alpha" and "beta"
        Set<String> mergedReadKeys = primary.getReadKeys();
        assertEquals("After informAdditionalUsage, primary should have two read keys", 2, mergedReadKeys.size());
        assertTrue("Primary readKeys should contain 'alpha'", mergedReadKeys.contains("alpha"));
        assertTrue("Primary readKeys should contain 'beta'", mergedReadKeys.contains("beta"));

        // Merging with an empty TrackingMap should leave the set unchanged
        TrackingMap<String, Integer> empty = new TrackingMap<>(new HashMap<>());
        primary.informAdditionalUsage(empty);
        assertEquals("Merging an empty map should not change the size", 2, primary.getReadKeys().size());
    }
}
