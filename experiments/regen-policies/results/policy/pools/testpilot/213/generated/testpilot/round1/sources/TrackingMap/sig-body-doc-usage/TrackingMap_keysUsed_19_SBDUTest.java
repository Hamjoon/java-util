package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link TrackingMap#keysUsed()} method.
 */
public class TrackingMap_keysUsed_19_SBDUTest {

    @Test
    public void testKeysUsed() {
        // Prepare a source map with three entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);
        source.put("gamma", 3);

        // Wrap it with a TrackingMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(source);

        // Initially no keys have been accessed.
        Set<String> initiallyUsed = trackingMap.keysUsed();
        assertTrue("No keys should be reported as used before any access", initiallyUsed.isEmpty());

        // Access a key via get().
        Integer valueAlpha = trackingMap.get("alpha");
        assertEquals(Integer.valueOf(1), valueAlpha);

        // The set returned by keysUsed() should now contain only "alpha".
        Set<String> afterGet = trackingMap.keysUsed();
        assertThat("After get(\"alpha\") only that key should be recorded",
                afterGet, Matchers.containsInAnyOrder("alpha"));

        // Access another key via containsKey().
        boolean hasBeta = trackingMap.containsKey("beta");
        assertTrue(hasBeta);

        // Now both "alpha" and "beta" should be recorded.
        Set<String> afterContains = trackingMap.keysUsed();
        assertThat("After get(\"alpha\") and containsKey(\"beta\") both keys should be recorded",
                afterContains, Matchers.containsInAnyOrder("alpha", "beta"));

        // Access a key that does not exist; it should still be recorded as accessed.
        trackingMap.get("delta"); // "delta" is not in the underlying map.

        Set<String> afterMissing = trackingMap.keysUsed();
        assertThat("Accessing a missing key should still be recorded",
                afterMissing, Matchers.containsInAnyOrder("alpha", "beta", "delta"));

        // Ensure that the set returned is a live view – further accesses are reflected.
        trackingMap.containsKey("gamma");
        Set<String> finalSet = trackingMap.keysUsed();
        assertThat("All accessed keys should be present",
                finalSet, Matchers.containsInAnyOrder("alpha", "beta", "delta", "gamma"));
    }
}
