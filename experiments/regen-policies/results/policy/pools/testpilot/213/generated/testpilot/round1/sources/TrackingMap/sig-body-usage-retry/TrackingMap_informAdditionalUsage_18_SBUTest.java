package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code informAdditionalUsage(TrackingMap)} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_18_SBUTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- Set up first tracking map and record some accesses -----
        Map<String, Integer> source1 = new HashMap<>();
        source1.put("a", 1);
        source1.put("b", 2);
        source1.put("c", 3);
        TrackingMap<String, Integer> map1 = new TrackingMap<>(source1);

        // Access keys "a" and "b" – this should register them in map1's read‑keys set.
        // NOTE: use the TrackingMap's own get method so that usage is recorded.
        map1.get("a");
        map1.get("b");

        // Verify that only the accessed keys are recorded.
        assertThat(map1.keysUsed(), Matchers.containsInAnyOrder("a", "b"));

        // ----- Set up second tracking map and record a different set of accesses -----
        Map<String, Integer> source2 = new HashMap<>(source1);
        TrackingMap<String, Integer> map2 = new TrackingMap<>(source2);

        // Access keys "b" and "c".
        map2.get("b");
        map2.get("c");

        // Verify the second map's recorded keys.
        assertThat(map2.keysUsed(), Matchers.containsInAnyOrder("b", "c"));

        // ----- Merge usage information from map2 into map1 -----
        map1.informAdditionalUsage(map2);

        // After merging, map1 should contain the union of both key sets.
        assertThat(map1.keysUsed(), Matchers.containsInAnyOrder("a", "b", "c"));

        // Ensure that map2's own usage data remains unchanged.
        assertThat(map2.keysUsed(), Matchers.containsInAnyOrder("b", "c"));
    }
}
