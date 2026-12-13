package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMap_informAdditionalUsage_18_SBDUTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- arrange ---------------------------------------------------------
        Map<String, Integer> source1 = new HashMap<>();
        source1.put("a", 1);
        source1.put("b", 2);
        TrackingMap<String, Integer> map1 = new TrackingMap<>(source1);

        Map<String, Integer> source2 = new HashMap<>();
        source2.put("c", 3);
        source2.put("d", 4);
        TrackingMap<String, Integer> map2 = new TrackingMap<>(source2);

        // Access some keys so that each map records usage
        assertEquals(Integer.valueOf(1), map1.get("a"));
        assertEquals(Integer.valueOf(3), map2.get("c"));

        // Verify the initial usage sets are as expected
        Set<String> keys1Before = map1.keysUsed();
        Set<String> keys2Before = map2.keysUsed();
        assertTrue("map1 should have recorded key 'a'", keys1Before.contains("a"));
        assertFalse("map1 should not have recorded key 'c' yet", keys1Before.contains("c"));
        assertTrue("map2 should have recorded key 'c'", keys2Before.contains("c"));
        assertFalse("map2 should not have recorded key 'a' yet", keys2Before.contains("a"));

        // ----- act -------------------------------------------------------------
        // Merge the usage information from map2 into map1
        map1.informAdditionalUsage(map2);

        // ----- assert ----------------------------------------------------------
        // map1 must now contain the union of both usage sets
        Set<String> keys1After = map1.keysUsed();
        assertTrue("map1 should contain key 'a' after merge", keys1After.contains("a"));
        assertTrue("map1 should contain key 'c' after merge", keys1After.contains("c"));
        assertEquals("map1 should contain exactly two keys after merge", 2, keys1After.size());

        // map2's usage set must remain unchanged
        Set<String> keys2After = map2.keysUsed();
        assertEquals("map2's usage set should be unchanged after merge", keys2Before, keys2After);
    }
}
