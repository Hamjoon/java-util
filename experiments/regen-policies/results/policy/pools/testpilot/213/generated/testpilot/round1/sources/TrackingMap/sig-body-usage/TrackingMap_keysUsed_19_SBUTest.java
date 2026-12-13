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
public class TrackingMap_keysUsed_19_SBUTest {

    @Test
    public void testKeysUsed() {
        // Prepare a backing map with three entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);
        source.put("gamma", 3);

        // Wrap it with TrackingMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(source);

        // Access a couple of keys via different map operations.
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));   // get() should be tracked
        assertTrue(trackingMap.containsKey("beta"));                  // containsKey() should be tracked

        // Do NOT access "gamma" – it should remain untracked.

        // Verify that keysUsed reports exactly the accessed keys.
        Set<String> usedKeys = trackingMap.keysUsed();
        assertEquals("Exactly two keys should be reported as used", 2, usedKeys.size());
        assertThat("Used keys should be alpha and beta (any order)",
                usedKeys, Matchers.containsInAnyOrder("alpha", "beta"));

        // Access the remaining key and verify the set updates accordingly.
        assertEquals(Integer.valueOf(3), trackingMap.get("gamma"));
        Set<String> usedKeysAfter = trackingMap.keysUsed();
        assertEquals("All three keys should now be reported as used", 3, usedKeysAfter.size());
        assertThat("Used keys should now contain alpha, beta, and gamma",
                usedKeysAfter, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
    }
}
