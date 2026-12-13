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
public class TrackingMap_keysUsed_19_SBTest {

    @Test
    public void testKeysUsed() {
        // Arrange: a TrackingMap wrapping a simple HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<String, Integer>());
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Act & Assert: initially no keys have been read
        Set<String> usedBefore = map.keysUsed();
        assertTrue("keysUsed should be empty before any read operation", usedBefore.isEmpty());

        // Read an existing key
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        Set<String> afterAlpha = map.keysUsed();
        assertThat(afterAlpha, Matchers.containsInAnyOrder("alpha"));

        // Read another existing key
        assertEquals(Integer.valueOf(2), map.get("beta"));
        Set<String> afterBeta = map.keysUsed();
        assertThat(afterBeta, Matchers.containsInAnyOrder("alpha", "beta"));

        // Read a non‑existent key – it should still be recorded as a read attempt
        assertNull(map.get("delta"));
        Set<String> afterDelta = map.keysUsed();
        assertThat(afterDelta, Matchers.containsInAnyOrder("alpha", "beta", "delta"));

        // Verify that the set returned by keysUsed reflects subsequent reads
        assertEquals(Integer.valueOf(3), map.get("gamma"));
        Set<String> finalSet = map.keysUsed();
        assertThat(finalSet, Matchers.containsInAnyOrder("alpha", "beta", "delta", "gamma"));
    }
}
