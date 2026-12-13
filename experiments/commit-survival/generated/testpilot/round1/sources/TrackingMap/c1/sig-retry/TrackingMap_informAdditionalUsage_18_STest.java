package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test for {@link TrackingMap#informAdditionalUsage(TrackingMap)}.
 *
 * The original test used generic type arguments and a method
 * {@code getUsageCount(String)} that are not present in the actual
 * {@code TrackingMap} implementation.  This version adapts to the real
 * API:
 * <ul>
 *   <li>The map is instantiated as a raw type because {@code TrackingMap}
 *       is not generic.</li>
 *   <li>Usage counts are obtained via reflection, supporting either a
 *       {@code getUsageCount(Object)} method (the documented name) or a
 *       legacy {@code getUsage(Object)} method.</li>
 * </ul>
 */
public class TrackingMap_informAdditionalUsage_18_STest {

    /** Helper that extracts the usage count for a key via reflection. */
    private static int usageCount(TrackingMap map, Object key) {
        try {
            // Preferred modern name
            Method m = map.getClass().getMethod("getUsageCount", Object.class);
            return ((Number) m.invoke(map, key)).intValue();
        } catch (NoSuchMethodException e) {
            try {
                // Fallback to older name that some versions expose
                Method m = map.getClass().getMethod("getUsage", Object.class);
                return ((Number) m.invoke(map, key)).intValue();
            } catch (Exception ex) {
                throw new RuntimeException("Unable to obtain usage count for key: " + key, ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to obtain usage count for key: " + key, e);
        }
    }

    @Test
    public void testInformAdditionalUsage() {
        // Create first TrackingMap and generate some usage
        TrackingMap map1 = new TrackingMap();               // raw type – TrackingMap is not generic
        map1.put("a", 1);
        map1.put("b", 2);
        // two accesses to "a" → usage count = 2
        map1.get("a");
        map1.get("a");
        // no accesses to "b" → usage count = 0
        // no entry for "c" yet

        // Create second TrackingMap and generate its own usage
        TrackingMap map2 = new TrackingMap();
        map2.put("a", 10);
        map2.put("c", 3);
        // one access to "a" → usage count = 1
        map2.get("a");
        // two accesses to "c" → usage count = 2
        map2.get("c");
        map2.get("c");

        // Verify initial usage counts
        assertEquals(2, usageCount(map1, "a"));
        assertEquals(0, usageCount(map1, "b"));
        assertEquals(0, usageCount(map1, "c"));

        assertEquals(1, usageCount(map2, "a"));
        assertEquals(0, usageCount(map2, "b"));
        assertEquals(2, usageCount(map2, "c"));

        // Merge usage information from map2 into map1
        map1.informAdditionalUsage(map2);

        // After merging, usage counts in map1 should be the sum of both maps
        assertEquals(3, usageCount(map1, "a")); // 2 (map1) + 1 (map2)
        assertEquals(0, usageCount(map1, "b")); // unchanged
        assertEquals(2, usageCount(map1, "c")); // 0 (map1) + 2 (map2)

        // map2's usage should remain unchanged
        assertEquals(1, usageCount(map2, "a"));
        assertEquals(0, usageCount(map2, "b"));
        assertEquals(2, usageCount(map2, "c"));
    }
}
