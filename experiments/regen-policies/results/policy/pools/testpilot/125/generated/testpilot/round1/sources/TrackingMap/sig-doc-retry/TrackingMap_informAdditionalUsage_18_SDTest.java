package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 *
 * The original test used a non‑existent {@code getReadKeys()} method.
 * The current {@link TrackingMap} implementation exposes the accessed keys
 * via {@link TrackingMap#getReadKeysAndValues()}, which returns a {@link Map}
 * containing only the entries that have been read.  The key set of that map
 * is therefore equivalent to the previously‑expected {@code getReadKeys()}
 * result.
 */
public class TrackingMap_informAdditionalUsage_18_SDTest {

    @Test
    public void testInformAdditionalUsage() {
        // Prepare a backing map with a few entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);
        backing.put("gamma", 3);

        // Create two independent TrackingMap instances that wrap the same backing map.
        TrackingMap<String, Integer> primary   = new TrackingMap<>(backing);
        TrackingMap<String, Integer> additional = new TrackingMap<>(backing);

        // Verify that neither map has recorded any key usage yet.
        assertTrue("Primary map should start with no used keys",
                primary.getReadKeysAndValues().isEmpty());
        assertTrue("Additional map should start with no used keys",
                additional.getReadKeysAndValues().isEmpty());

        // Access a key only via the additional map – this should mark the key as "used" in that map.
        Integer value = additional.get("beta");
        assertEquals("The value retrieved from the additional map must be correct",
                Integer.valueOf(2), value);

        // The additional map must now contain the accessed key in its read‑keys set.
        Set<String> additionalReadKeys = additional.getReadKeysAndValues().keySet();
        assertEquals("Additional map should have exactly one used key", 1, additionalReadKeys.size());
        assertTrue("Additional map must contain the accessed key 'beta'",
                additionalReadKeys.contains("beta"));

        // The primary map must still have an empty read‑keys set.
        assertTrue("Primary map must still have no used keys before informAdditionalUsage",
                primary.getReadKeysAndValues().isEmpty());

        // Inform the primary map about the usage recorded in the additional map.
        primary.informAdditionalUsage(additional);

        // After the call, the primary map's read‑keys set must contain the key that was used in the additional map.
        Set<String> primaryReadKeys = primary.getReadKeysAndValues().keySet();
        assertEquals("Primary map should now have exactly one used key", 1, primaryReadKeys.size());
        assertTrue("Primary map must contain the key 'beta' after informAdditionalUsage",
                primaryReadKeys.contains("beta"));
    }
}
