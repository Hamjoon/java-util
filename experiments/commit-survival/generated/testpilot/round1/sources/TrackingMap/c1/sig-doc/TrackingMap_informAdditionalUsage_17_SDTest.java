package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code informAdditionalUsage(Collection<K>)} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_17_SDTest {

    @Test
    public void testInformAdditionalUsage() {
        // Arrange: create a simple backing map and wrap it with TrackingMap
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Act: access a key normally (this should be recorded automatically)
        trackingMap.get("a");

        // Act: inform the map of additional keys that were used elsewhere
        trackingMap.informAdditionalUsage(Arrays.asList("c", "d"));

        // Assert: the read‑keys collection must contain the originally accessed key
        // and the additional keys supplied via informAdditionalUsage
        assertTrue("Read keys should contain 'a'", trackingMap.getReadKeys().contains("a"));
        assertTrue("Read keys should contain 'c'", trackingMap.getReadKeys().contains("c"));
        assertTrue("Read keys should contain 'd'", trackingMap.getReadKeys().contains("d"));

        // Assert: the size of the read‑keys collection must be greater than the size of the
        // underlying map's keySet because we added keys that are not present in the map.
        assertThat("Read keys size should exceed keySet size",
                trackingMap.getReadKeys().size(),
                Matchers.greaterThan(trackingMap.keySet().size()));
    }
}
