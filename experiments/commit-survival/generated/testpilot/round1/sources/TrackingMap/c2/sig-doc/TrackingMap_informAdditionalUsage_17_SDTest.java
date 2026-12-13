package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TrackingMap_informAdditionalUsage_17_SDTest {

    @Test
    public void testInformAdditionalUsage() {
        // Arrange: create a simple backing map and wrap it with TrackingMap
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Pre‑condition: no keys have been recorded as read yet
        assertTrue(trackingMap.getReadKeys().isEmpty());

        // Act: inform the map that additional keys have been used
        Collection<String> additional = Arrays.asList("beta", "gamma");
        trackingMap.informAdditionalUsage(additional);

        // Assert: the additional keys are now part of the read‑keys collection
        Set<String> readKeys = trackingMap.getReadKeys();
        assertThat(readKeys, hasSize(2));
        assertThat(readKeys, containsInAnyOrder("beta", "gamma"));

        // The read‑keys collection should now be larger than the actual key set of the wrapped map
        assertThat(readKeys.size(), greaterThan(backing.keySet().size()));
    }
}
