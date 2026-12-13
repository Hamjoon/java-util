package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage(TrackingMap<K,V>)} method of {@link TrackingMap}.
 * The test verifies that usage information (the set of accessed keys) from a second
 * {@code TrackingMap} is correctly merged into the first one and that subsequent
 * {@code expungeUnused()} respects the merged usage data.
 */
public class TrackingMap_informAdditionalUsage_18_SUTest {

    @Test
    public void testInformAdditionalUsage() {
        // --------------------------------------------------------------------
        // 1. Prepare two independent source maps
        // --------------------------------------------------------------------
        Map<String, Integer> source1 = new HashMap<>();
        source1.put("a", 1);
        source1.put("b", 2);
        source1.put("c", 3);

        Map<String, Integer> source2 = new HashMap<>();
        source2.put("d", 4);
        source2.put("e", 5);
        source2.put("f", 6);

        // --------------------------------------------------------------------
        // 2. Wrap them with TrackingMap instances
        // --------------------------------------------------------------------
        TrackingMap<String, Integer> map1 = new TrackingMap<>(source1);
        TrackingMap<String, Integer> map2 = new TrackingMap<>(source2);

        // --------------------------------------------------------------------
        // 3. Access a subset of keys in each map – this populates the usage set
        // --------------------------------------------------------------------
        map1.get("a");               // mark "a" as used in map1
        map1.get("b");               // mark "b" as used in map1
        map2.get("e");               // mark "e" as used in map2
        map2.get("f");               // mark "f" as used in map2

        // Verify the initial usage sets are as expected
        Set<String> map1UsedBefore = map1.keysUsed();
        assertThat("map1 usage before merge", map1UsedBefore,
                Matchers.containsInAnyOrder("a", "b"));

        Set<String> map2Used = map2.keysUsed();
        assertThat("map2 usage before merge", map2Used,
                Matchers.containsInAnyOrder("e", "f"));

        // --------------------------------------------------------------------
        // 4. Merge usage information from map2 into map1
        // --------------------------------------------------------------------
        map1.informAdditionalUsage(map2);

        // After merging, map1's usage set must contain its own keys plus those from map2
        Set<String> map1UsedAfter = map1.keysUsed();
        assertThat("map1 usage after merge", map1UsedAfter,
                Matchers.containsInAnyOrder("a", "b", "e", "f"));

        // Ensure map2's usage set remains unchanged (merge is one‑way)
        Set<String> map2UsedAfter = map2.keysUsed();
        assertThat("map2 usage after merge (should be unchanged)", map2UsedAfter,
                Matchers.containsInAnyOrder("e", "f"));

        // --------------------------------------------------------------------
        // 5. Expunge unused entries from map1 and verify only used entries remain
        // --------------------------------------------------------------------
        map1.expungeUnused();

        Map<String, Integer> remaining = map1.getWrappedMap();
        // Only "a" and "b" were present in the original map1 and marked as used.
        // "c" was never accessed and must be removed.
        assertEquals("Number of entries after expunge", 2, remaining.size());
        assertTrue("Entry 'a' should remain",   remaining.containsKey("a"));
        assertTrue("Entry 'b' should remain",   remaining.containsKey("b"));
        assertFalse("Entry 'c' should have been removed", remaining.containsKey("c"));
    }
}
