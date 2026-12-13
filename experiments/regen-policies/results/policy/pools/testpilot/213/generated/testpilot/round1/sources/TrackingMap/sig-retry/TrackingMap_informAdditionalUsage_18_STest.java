package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 * The test verifies that usage statistics from a second {@code TrackingMap}
 * are correctly merged into the first one without altering the key set of
 * the receiving map.
 */
public class TrackingMap_informAdditionalUsage_18_STest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // ----- set‑up first map -------------------------------------------------
        TrackingMap<String, Integer> map1 = new TrackingMap<String, Integer>();
        map1.put("a", 1);
        map1.put("b", 2);

        // generate usage: a → 2 accesses, b → 1 access
        map1.get("a");
        map1.get("a");
        map1.get("b");

        // ----- set‑up second map (additional usage) ----------------------------
        TrackingMap<String, Integer> map2 = new TrackingMap<String, Integer>();
        map2.put("a", 10);   // same key as in map1
        map2.put("c", 30);   // new key, not present in map1

        // generate usage: a → 1 access, c → 3 accesses
        map2.get("a");
        map2.get("c");
        map2.get("c");
        map2.get("c");

        // ----- invoke the method under test ------------------------------------
        map1.informAdditionalUsage(map2);

        // ----- verify that usage counts have been merged correctly -------------
        // Access the private 'usage' field via reflection (the public API does
        // not expose usage counts directly).
        Field usageField = TrackingMap.class.getDeclaredField("usage");
        usageField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Integer> usage = (Map<String, Integer>) usageField.get(map1);

        // Expected usage:
        // a : 2 (from map1) + 1 (from map2) = 3
        // b : 1 (from map1) + 0 (from map2) = 1
        // c : 0 (from map1) + 3 (from map2) = 3
        assertEquals("Usage for key 'a' should be summed", Integer.valueOf(3), usage.get("a"));
        assertEquals("Usage for key 'b' should remain unchanged", Integer.valueOf(1), usage.get("b"));
        assertEquals("Usage for key 'c' should be taken from the additional map", Integer.valueOf(3), usage.get("c"));

        // ----- verify that the key set of map1 has NOT been altered -------------
        assertTrue("Map1 should still contain key 'a'", map1.containsKey("a"));
        assertTrue("Map1 should still contain key 'b'", map1.containsKey("b"));
        assertFalse("Map1 should NOT contain key 'c' after informAdditionalUsage", map1.containsKey("c"));
    }
}
