package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage(TrackingMap)} method of {@link TrackingMap}.
 * The test verifies that usage information (i.e., which keys have been accessed)
 * is correctly merged from a second {@code TrackingMap} into the first one.
 */
public class TrackingMap_informAdditionalUsage_18_SUTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- Setup first map (map1) -----
        Map<String, Integer> source1 = new HashMap<>();
        source1.put("a", 1);
        source1.put("b", 2);
        source1.put("c", 3);
        TrackingMap<String, Integer> map1 = new TrackingMap<>(source1);

        // ----- Setup second map (map2) -----
        Map<String, Integer> source2 = new HashMap<>();
        source2.put("b", 20);   // same key as in map1, different value
        source2.put("d", 4);    // key not present in map1
        TrackingMap<String, Integer> map2 = new TrackingMap<>(source2);

        // Access keys in map2 to mark them as "used"
        assertEquals(Integer.valueOf(20), map2.get("b")); // marks "b" as used
        assertTrue(map2.containsKey("d"));                // marks "d" as used

        // At this point map1 has not accessed any keys
        Set<String> map1UsedBefore = map1.keysUsed();
        assertTrue("map1 should have no used keys before merging", map1UsedBefore.isEmpty());

        // ----- Merge usage information from map2 into map1 -----
        map1.informAdditionalUsage(map2);

        // Verify that map1 now knows about the keys used in map2
        Set<String> map1UsedAfter = map1.keysUsed();
        assertTrue("map1 should contain key 'b' after merging usage", map1UsedAfter.contains("b"));
        assertTrue("map1 should contain key 'd' after merging usage", map1UsedAfter.contains("d"));
        // No other keys should be marked as used
        assertEquals("Only two keys should be marked as used", 2, map1UsedAfter.size());

        // ----- Verify that expungeUnused respects the merged usage -----
        map1.expungeUnused(); // should remove entries not marked as used

        Map<String, Integer> remaining = map1.getWrappedMap();
        // "b" was marked as used, so it must remain
        assertTrue("Entry for key 'b' must remain after expungeUnused", remaining.containsKey("b"));
        // "a" and "c" were never used, so they must be removed
        assertFalse("Entry for key 'a' must be removed after expungeUnused", remaining.containsKey("a"));
        assertFalse("Entry for key 'c' must be removed after expungeUnused", remaining.containsKey("c"));
        // "d" was not present in map1's underlying map, so it cannot appear
        assertFalse("Entry for key 'd' should not appear in map1's underlying map", remaining.containsKey("d"));
    }
}
