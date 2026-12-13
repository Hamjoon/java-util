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
 * Tests the {@code keysUsed()} method of {@link TrackingMap}.
 */
public class TrackingMap_keysUsed_19_SBUTest {

    @Test
    public void testKeysUsed() {
        // Prepare a backing map with three entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);
        source.put("gamma", 3);

        // Wrap the source map with a TrackingMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(source);

        // No keys have been accessed yet – the set should be empty.
        Set<String> initiallyUsed = trackingMap.keysUsed();
        assertTrue("Initially no keys should be reported as used", initiallyUsed.isEmpty());

        // Access a couple of keys via different read operations.
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));          // get()
        assertTrue(trackingMap.containsKey("beta"));                        // containsKey()

        // Verify that only the accessed keys are reported.
        Set<String> usedAfterAccess = trackingMap.keysUsed();
        assertThat("keysUsed should contain exactly the accessed keys",
                usedAfterAccess, Matchers.containsInAnyOrder("alpha", "beta"));
        assertFalse("Unaccessed key 'gamma' must not be present",
                usedAfterAccess.contains("gamma"));

        // Access the remaining key and ensure the set grows accordingly.
        assertEquals(Integer.valueOf(3), trackingMap.get("gamma"));
        Set<String> usedAfterAll = trackingMap.keysUsed();
        assertThat("After accessing all keys, keysUsed should contain all three",
                usedAfterAll, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
    }
}
