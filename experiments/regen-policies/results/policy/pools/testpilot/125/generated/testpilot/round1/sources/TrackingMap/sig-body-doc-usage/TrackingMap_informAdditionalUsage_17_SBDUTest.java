package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMap_informAdditionalUsage_17_SBDUTest {

    @Test
    public void testInformAdditionalUsage() {
        // Prepare a source map with three entries
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        // Create the TrackingMap wrapping the source map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(source);

        // Access a single key through the TrackingMap – this should record the key as used
        // TrackingMap implements Map, so we can call get directly
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));

        // Verify that only the accessed key is present in the used‑keys set at this point
        Set<String> usedBefore = trackingMap.keysUsed();
        assertEquals(Collections.singleton("a"), usedBefore);

        // Prepare an additional collection of keys that were used elsewhere
        Collection<String> additionalKeys = Arrays.asList("b", "c");

        // Merge the additional usage information into the tracking map
        trackingMap.informAdditionalUsage(additionalKeys);

        // After merging, the used‑keys set should contain all three keys
        Set<String> usedAfter = trackingMap.keysUsed();
        assertEquals(3, usedAfter.size());
        assertTrue(usedAfter.containsAll(Arrays.asList("a", "b", "c")));

        // Ensure that the underlying map still contains all entries (informAdditionalUsage
        // must not modify the map contents)
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));
        assertEquals(Integer.valueOf(2), trackingMap.get("b"));
        assertEquals(Integer.valueOf(3), trackingMap.get("c"));
    }
}
