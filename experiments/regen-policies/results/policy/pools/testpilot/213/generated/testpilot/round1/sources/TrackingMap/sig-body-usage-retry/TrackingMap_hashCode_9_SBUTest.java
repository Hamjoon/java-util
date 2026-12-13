package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#hashCode()} implementation.
 * The contract of {@code hashCode()} for {@code TrackingMap} is to delegate to the
 * underlying map's {@code hashCode()} method. This test verifies that behavior
 * under various map mutations and across distinct instances.
 */
public class TrackingMap_hashCode_9_SBUTest {

    @Test
    public void testHashCode() {
        // --- Setup two maps with identical content ---
        Map<String, Integer> reference = new HashMap<>();
        reference.put("alpha", 1);
        reference.put("beta", 2);

        // TrackingMap does not have a no‑arg constructor; initialise it with an empty backing map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("alpha", 1);
        trackingMap.put("beta", 2);

        // The hash codes must be equal because the contents are the same.
        assertEquals("Hash code should match the underlying map's hash code",
                reference.hashCode(), trackingMap.hashCode());

        // --- Mutate both maps in the same way and re‑assert equality ---
        trackingMap.put("gamma", 3);
        reference.put("gamma", 3);
        assertEquals("Hash code must reflect added entry",
                reference.hashCode(), trackingMap.hashCode());

        // Remove an entry from both maps.
        trackingMap.remove("alpha");
        reference.remove("alpha");
        assertEquals("Hash code must reflect removed entry",
                reference.hashCode(), trackingMap.hashCode());

        // --- Verify consistency of hashCode on repeated calls ---
        int firstCall = trackingMap.hashCode();
        int secondCall = trackingMap.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations",
                firstCall, secondCall);

        // --- Compare with a different TrackingMap having different content ---
        TrackingMap<String, Integer> differentMap = new TrackingMap<>(new HashMap<>());
        differentMap.put("beta", 2);
        differentMap.put("gamma", 3);
        // The maps now differ (differentMap lacks the entry that was removed from trackingMap)
        assertNotEquals("Different map contents must yield different hash codes",
                trackingMap.hashCode(), differentMap.hashCode());
    }
}
