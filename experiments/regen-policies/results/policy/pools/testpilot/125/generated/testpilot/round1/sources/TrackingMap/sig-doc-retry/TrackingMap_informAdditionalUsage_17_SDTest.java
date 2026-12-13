package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage(Collection<K>)} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_17_SDTest {

    @Test
    public void testInformAdditionalUsage() {
        // Create a TrackingMap that wraps a regular HashMap and populate it with three entries.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Access one key so that it is recorded as "used".
        assertEquals(Integer.valueOf(1), map.get("a"));

        // Verify that only the accessed key "a" is currently recorded.
        Set<String> accessedBefore = map.getAccessed();
        assertThat(accessedBefore, contains("a"));

        // Prepare an additional collection of keys that we want to mark as used.
        Collection<String> additional = Arrays.asList("b", "c");

        // Inform the map about the additional usage.
        map.informAdditionalUsage(additional);

        // After informing, the accessed set should contain all three keys.
        Set<String> accessedAfter = map.getAccessed();
        assertThat(accessedAfter, containsInAnyOrder("a", "b", "c"));

        // Calling informAdditionalUsage again with a subset should not change the set.
        map.informAdditionalUsage(Arrays.asList("a"));
        Set<String> accessedFinal = map.getAccessed();
        assertThat(accessedFinal, containsInAnyOrder("a", "b", "c"));
    }
}
