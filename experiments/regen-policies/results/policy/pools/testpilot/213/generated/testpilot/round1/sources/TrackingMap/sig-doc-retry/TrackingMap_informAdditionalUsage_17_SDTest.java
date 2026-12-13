package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
        // Create a TrackingMap with an explicit backing map (the default constructor is not available).
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Access a single key to mark it as "used".
        assertEquals(Integer.valueOf(1), map.get("a"));

        // Verify that only "a" is currently recorded as accessed.
        Set<String> accessedBefore = map.getAccessedKeySet();   // method name in current API
        assertThat(accessedBefore, Matchers.contains("a"));

        // Prepare an additional collection of keys that we want to merge into the usage set.
        Collection<String> additional = Arrays.asList("b", "c");

        // Call the method under test.
        map.informAdditionalUsage(additional);

        // After merging, the accessed‑keys set should contain all three keys.
        Set<String> accessedAfter = map.getAccessedKeySet();    // method name in current API
        assertThat(accessedAfter, Matchers.containsInAnyOrder("a", "b", "c"));
    }
}
