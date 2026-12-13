package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage(TrackingMap)} method of {@link TrackingMap}.
 * The method should merge the set of accessed keys from the supplied map into the
 * current map's tracking set.
 */
public class TrackingMap_informAdditionalUsage_18_SBUTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- set‑up first tracking map -----
        Map<String, Integer> source1 = new HashMap<>();
        source1.put("alpha", 1);
        source1.put("beta", 2);
        source1.put("gamma", 3);
        TrackingMap<String, Integer> map1 = new TrackingMap<>(source1);

        // Access a single key so that it is recorded in map1's read‑keys set
        assertEquals(Integer.valueOf(1), map1.get("alpha"));
        Set<String> keysUsedMap1Before = map1.keysUsed();
        assertTrue("map1 should have recorded only 'alpha'", keysUsedMap1Before.contains("alpha"));
        assertEquals(1, keysUsedMap1Before.size());

        // ----- set‑up second tracking map -----
        Map<String, Integer> source2 = new HashMap<>();
        source2.put("delta", 4);
        source2.put("epsilon", 5);
        source2.put("zeta", 6);
        TrackingMap<String, Integer> map2 = new TrackingMap<>(source2);

        // Access two keys in map2
        assertEquals(Integer.valueOf(4), map2.get("delta"));
        assertEquals(Integer.valueOf(5), map2.get("epsilon"));
        Set<String> keysUsedMap2 = map2.keysUsed();
        assertTrue(keysUsedMap2.contains("delta"));
        assertTrue(keysUsedMap2.contains("epsilon"));
        assertEquals(2, keysUsedMap2.size());

        // ----- merge usage patterns -----
        map1.informAdditionalUsage(map2);

        // After merging, map1 should contain the union of its own keys and map2's keys
        Set<String> keysUsedMap1After = map1.keysUsed();
        assertTrue("merged set should contain original key 'alpha'", keysUsedMap1After.contains("alpha"));
        assertTrue("merged set should contain key from map2 'delta'", keysUsedMap1After.contains("delta"));
        assertTrue("merged set should contain key from map2 'epsilon'", keysUsedMap1After.contains("epsilon"));
        assertEquals("merged set should have exactly three keys", 3, keysUsedMap1After.size());

        // Ensure map2's tracking set is unchanged by the merge
        Set<String> keysUsedMap2After = map2.keysUsed();
        assertEquals("map2's keysUsed should remain unchanged", keysUsedMap2, keysUsedMap2After);
    }
}
