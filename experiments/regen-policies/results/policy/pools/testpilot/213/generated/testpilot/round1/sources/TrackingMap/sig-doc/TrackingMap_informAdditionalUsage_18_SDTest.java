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
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_18_SDTest {

    @Test
    public void testInformAdditionalUsage() {
        // Primary TrackingMap – starts empty and will receive usage information.
        Map<String, Integer> primaryBacking = new HashMap<>();
        TrackingMap<String, Integer> primary = new TrackingMap<>(primaryBacking);

        // Secondary TrackingMap – we will "use" some of its keys.
        Map<String, Integer> secondaryBacking = new HashMap<>();
        TrackingMap<String, Integer> secondary = new TrackingMap<>(secondaryBacking);

        // Populate the secondary map.
        secondary.put("alpha", 1);
        secondary.put("beta", 2);
        secondary.put("gamma", 3);

        // Access a subset of keys – this should mark them as "used".
        assertEquals(Integer.valueOf(1), secondary.get("alpha"));
        assertTrue(secondary.containsKey("beta")); // also marks "beta" as used
        // Do NOT touch "gamma" – it should remain unused.

        // Transfer the usage information to the primary map.
        primary.informAdditionalUsage(secondary);

        // Verify that the primary map now reports the transferred used keys.
        Set<String> usedKeys = primary.getKeysUsed();
        assertTrue("Primary map should contain transferred used key 'alpha'", usedKeys.contains("alpha"));
        assertTrue("Primary map should contain transferred used key 'beta'", usedKeys.contains("beta"));
        assertFalse("Primary map should NOT contain unused key 'gamma'", usedKeys.contains("gamma"));

        // The read‑keys view should also reflect the transferred keys.
        Set<String> readKeys = primary.getReadKeys();
        assertThat(readKeys, Matchers.hasItems("alpha", "beta"));
        assertThat(readKeys, Matchers.not(Matchers.hasItem("gamma")));
    }
}
