package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_17_SBDTest {

    @Test
    public void testInformAdditionalUsage() {
        // Arrange – create a backing map with a couple of entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);

        // Create the TrackingMap wrapper
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Act – read a key normally so the internal read‑keys collection is not empty
        trackingMap.get("alpha"); // should record "alpha" as a read key

        // Verify the initial state of the read‑keys collection
        Collection<String> initialReadKeys = trackingMap.getReadKeys();
        assertThat(initialReadKeys, Matchers.containsInAnyOrder("alpha"));

        // Act – inform the map of additional usage for keys that are not present in the backing map
        Collection<String> additional = Arrays.asList("gamma", "delta");
        trackingMap.informAdditionalUsage(additional);

        // Assert – the internal read‑keys collection now contains the original key plus the additional ones
        Collection<String> finalReadKeys = trackingMap.getReadKeys();
        assertThat(finalReadKeys, Matchers.containsInAnyOrder("alpha", "gamma", "delta"));
    }
}
