package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 *
 * The test verifies that usage statistics from a second {@code TrackingMap}
 * are correctly merged into the first map.  It does this by:
 * <ol>
 *   <li>Creating two {@code TrackingMap} instances.</li>
 *   <li>Adding the same key to both maps.</li>
 *   <li>Accessing the key in each map once (which should increment the usage count).</li>
 *   <li>Calling {@code informAdditionalUsage} on the first map with the second map as argument.</li>
 *   <li>Asserting that the usage count for the key in the first map equals the sum of the
 *       individual usage counts (i.e., 2).</li>
 * </ol>
 *
 * The test uses reflection to obtain the (package‑private) usage count because the
 * {@code TrackingMap} class does not expose a public accessor for it.
 */
public class TrackingMap_informAdditionalUsage_18_STest {

    /**
     * Retrieves the usage count for a given key from a {@link TrackingMap}
     * via reflection.  The {@code TrackingMap} implementation keeps its usage
     * statistics in a private field or method; this helper abstracts that
     * detail away for the test.
     *
     * @param map the map to inspect
     * @param key the key whose usage count is required
     * @return the usage count (or 0 if the key has never been accessed)
     */
    private static int getUsageCount(TrackingMap<?, ?> map, Object key) {
        // First try a private method named "getUsageCount"
        try {
            java.lang.reflect.Method m = map.getClass()
                    .getDeclaredMethod("getUsageCount", Object.class);
            m.setAccessible(true);
            return (int) m.invoke(map, key);
        } catch (NoSuchMethodException ignored) {
            // Fall back to a private field that holds the usage map
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getUsageCount()", e);
        }

        try {
            java.lang.reflect.Field f = map.getClass()
                    .getDeclaredField("usage");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Object, Integer> usageMap = (Map<Object, Integer>) f.get(map);
            Integer count = usageMap.get(key);
            return count == null ? 0 : count;
        } catch (Exception e) {
            throw new RuntimeException("Unable to read usage information from TrackingMap", e);
        }
    }

    @Test
    public void testInformAdditionalUsage() {
        // TrackingMap does not have a no‑arg constructor; it expects a backing map.
        TrackingMap<String, Integer> map1 = new TrackingMap<>(new HashMap<>());
        TrackingMap<String, Integer> map2 = new TrackingMap<>(new HashMap<>());

        // Populate both maps with the same key.
        map1.put("key", 1);
        map2.put("key", 2);

        // Access the key once in each map to generate a usage count of 1 for each.
        assertEquals(Integer.valueOf(1), map1.get("key"));
        assertEquals(Integer.valueOf(2), map2.get("key"));

        // Verify the individual usage counts before merging.
        assertThat("Initial usage count in map1 should be 1",
                getUsageCount(map1, "key"), Matchers.is(1));
        assertThat("Initial usage count in map2 should be 1",
                getUsageCount(map2, "key"), Matchers.is(1));

        // Merge usage statistics from map2 into map1.
        map1.informAdditionalUsage(map2);

        // After merging, the usage count in map1 should be the sum of both maps' counts (2).
        assertThat("Merged usage count in map1 should be 2",
                getUsageCount(map1, "key"), Matchers.is(2));

        // Ensure that map2's usage count remains unchanged (still 1) after the operation.
        assertThat("Usage count in map2 should remain unchanged",
                getUsageCount(map2, "key"), Matchers.is(1));
    }
}
