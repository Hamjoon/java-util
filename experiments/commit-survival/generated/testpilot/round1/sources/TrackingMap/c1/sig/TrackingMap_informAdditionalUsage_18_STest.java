package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_informAdditionalUsage_18_STest {

    @Test
    public void testInformAdditionalUsage() {
        // Create first TrackingMap and generate some usage
        TrackingMap<String, Integer> map1 = new TrackingMap<>();
        map1.put("a", 1);
        map1.put("b", 2);
        // two accesses to "a" → usage count = 2
        map1.get("a");
        map1.get("a");
        // no accesses to "b" → usage count = 0
        // no entry for "c" yet

        // Create second TrackingMap and generate its own usage
        TrackingMap<String, Integer> map2 = new TrackingMap<>();
        map2.put("a", 10);
        map2.put("c", 3);
        // one access to "a" → usage count = 1
        map2.get("a");
        // two accesses to "c" → usage count = 2
        map2.get("c");
        map2.get("c");

        // Verify initial usage counts
        assertEquals(2, map1.getUsageCount("a"));
        assertEquals(0, map1.getUsageCount("b"));
        assertEquals(0, map1.getUsageCount("c"));

        assertEquals(1, map2.getUsageCount("a"));
        assertEquals(0, map2.getUsageCount("b"));
        assertEquals(2, map2.getUsageCount("c"));

        // Merge usage information from map2 into map1
        map1.informAdditionalUsage(map2);

        // After merging, usage counts in map1 should be the sum of both maps
        assertEquals(3, map1.getUsageCount("a")); // 2 (map1) + 1 (map2)
        assertEquals(0, map1.getUsageCount("b")); // unchanged
        assertEquals(2, map1.getUsageCount("c")); // 0 (map1) + 2 (map2)

        // map2's usage should remain unchanged
        assertEquals(1, map2.getUsageCount("a"));
        assertEquals(0, map2.getUsageCount("b"));
        assertEquals(2, map2.getUsageCount("c"));
    }
}
