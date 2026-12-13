package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage(TrackingMap)} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_18_SDUTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- arrange -------------------------------------------------------
        // source maps with distinct key sets
        Map<String, Integer> source1 = new HashMap<>();
        source1.put("a", 1);
        source1.put("b", 2);

        Map<String, Integer> source2 = new HashMap<>();
        source2.put("b", 20);
        source2.put("c", 30);

        // wrap the source maps with TrackingMap
        TrackingMap<String, Integer> map1 = new TrackingMap<>(source1);
        TrackingMap<String, Integer> map2 = new TrackingMap<>(source2);

        // ----- act -----------------------------------------------------------
        // Access keys to record usage in each map
        assertEquals(Integer.valueOf(1), map1.get("a"));   // marks "a" used in map1
        assertEquals(Integer.valueOf(20), map2.get("b"));  // marks "b" used in map2
        assertEquals(Integer.valueOf(30), map2.get("c"));  // marks "c" used in map2

        // Verify initial usage sets before merging
        Set<String> usedInMap1 = map1.keysUsed();
        Set<String> usedInMap2 = map2.keysUsed();

        assertTrue("map1 should have recorded usage of 'a'", usedInMap1.contains("a"));
        assertFalse("map1 should not have recorded usage of 'b' yet", usedInMap1.contains("b"));
        assertFalse("map1 should not have recorded usage of 'c' yet", usedInMap1.contains("c"));

        assertTrue("map2 should have recorded usage of 'b'", usedInMap2.contains("b"));
        assertTrue("map2 should have recorded usage of 'c'", usedInMap2.contains("c"));

        // Merge usage information from map2 into map1
        map1.informAdditionalUsage(map2);

        // ----- assert ---------------------------------------------------------
        Set<String> mergedUsed = map1.keysUsed();

        // All keys used in either map should now be present in map1's usage set
        assertTrue("Merged usage should contain 'a' (original map1 usage)", mergedUsed.contains("a"));
        assertTrue("Merged usage should contain 'b' (from map2)", mergedUsed.contains("b"));
        assertTrue("Merged usage should contain 'c' (from map2)", mergedUsed.contains("c"));

        // Keys never accessed should remain absent
        assertFalse("Merged usage should not contain unrelated key 'd'", mergedUsed.contains("d"));

        // The underlying map of map1 must not magically acquire entries it never held
        assertFalse("Underlying map should not contain key 'c' after merge",
                map1.getWrappedMap().containsKey("c"));
    }
}
