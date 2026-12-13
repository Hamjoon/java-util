package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMap_informAdditionalUsage_17_SDUTest {

    @Test
    public void testInformAdditionalUsage() {
        // Prepare a source map with three entries
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);
        source.put("gamma", 3);

        // Create a TrackingMap wrapping the source map
        TrackingMap<String, Integer> tracker = new TrackingMap<>(source);

        // Access a single key to mark it as used
        assertEquals(Integer.valueOf(1), tracker.get("alpha"));
        // At this point only "alpha" should be recorded as used
        Set<String> usedBefore = tracker.keysUsed();
        assertTrue(usedBefore.contains("alpha"));
        assertEquals(1, usedBefore.size());

        // Prepare an additional collection of keys (including one already used and one not present in the map)
        Collection<String> additional = Arrays.asList("alpha", "beta", "delta");

        // Merge the additional usage information
        tracker.informAdditionalUsage(additional);

        // Verify that the used‑keys set now contains the union of the original and the additional collection
        Set<String> usedAfter = tracker.keysUsed();
        // "alpha" was already present, "beta" should be added, "delta" should be added even though it is not a key in the underlying map
        assertTrue(usedAfter.containsAll(Arrays.asList("alpha", "beta", "delta")));
        assertEquals(3, usedAfter.size());

        // Ensure that the underlying map has not been altered by the informAdditionalUsage call
        Map<String, Integer> wrapped = tracker.getWrappedMap();
        assertEquals(Integer.valueOf(1), wrapped.get("alpha"));
        assertEquals(Integer.valueOf(2), wrapped.get("beta"));
        assertEquals(Integer.valueOf(3), wrapped.get("gamma"));
        assertNull(wrapped.get("delta")); // "delta" was never added to the map
    }
}
