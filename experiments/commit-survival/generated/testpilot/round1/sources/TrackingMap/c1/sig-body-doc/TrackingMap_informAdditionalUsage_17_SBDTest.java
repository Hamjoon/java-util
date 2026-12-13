package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMap_informAdditionalUsage_17_SBDTest {

    @Test
    public void testInformAdditionalUsage() {
        // Prepare a backing map with a couple of entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);

        // Wrap it with TrackingMap
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // At this point no keys have been read
        assertTrue(trackingMap.getReadKeys().isEmpty());

        // Inform additional usage with a collection that contains
        //   - a key that exists in the map ("one")
        //   - a key that does NOT exist in the map ("three")
        Collection<String> additional = Arrays.asList("one", "three");
        trackingMap.informAdditionalUsage(additional);

        // Verify that the internal read‑keys collection now contains both keys
        Set<String> readKeys = trackingMap.getReadKeys();
        assertEquals(2, readKeys.size());
        assertTrue(readKeys.containsAll(additional));

        // Calling informAdditionalUsage again with overlapping keys should not duplicate entries
        trackingMap.informAdditionalUsage(Collections.singleton("one"));
        assertEquals(2, trackingMap.getReadKeys().size()); // still only two distinct keys
    }
}
