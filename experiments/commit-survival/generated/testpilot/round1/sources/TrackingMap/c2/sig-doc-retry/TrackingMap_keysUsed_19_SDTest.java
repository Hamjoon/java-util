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
public class TrackingMap_keysUsed_19_SDTest {

    @Test
    public void testKeysUsed() {
        // Prepare a backing map with three entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);
        backing.put("gamma", 3);

        // Wrap it with TrackingMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Access two of the keys via get() and containsKey().
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));      // read "alpha"
        assertTrue(trackingMap.containsKey("beta"));                    // read "beta"

        // Do not touch "gamma".
        // Access "alpha" again to ensure duplicate reads do not affect the set.
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));

        // Retrieve the set of used keys.
        Set<String> usedKeys = trackingMap.keysUsed();

        // Verify that only the accessed keys are present.
        assertThat(usedKeys, Matchers.containsInAnyOrder("alpha", "beta"));
        assertFalse("Key 'gamma' should not be reported as used", usedKeys.contains("gamma"));

        // The set should be a snapshot – modifications to the map after the call
        // should not affect the previously obtained set.
        trackingMap.get("gamma"); // now "gamma" is accessed

        // Verify that the previously captured set has not changed.
        assertThat("Set should not change after further accesses",
                   usedKeys,
                   Matchers.containsInAnyOrder("alpha", "beta"));
        assertFalse("Set should still not contain 'gamma' after it was accessed later",
                    usedKeys.contains("gamma"));
    }
}
