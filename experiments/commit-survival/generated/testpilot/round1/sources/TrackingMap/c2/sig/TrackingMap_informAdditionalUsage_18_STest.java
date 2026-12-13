package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
 * The test uses the public {@code getUsageCount(Object)} method that {@code TrackingMap}
 * provides for inspecting usage statistics.
 */
public class TrackingMap_informAdditionalUsage_18_STest {

    @Test
    public void testInformAdditionalUsage() {
        // Create two TrackingMap instances with the same generic types.
        TrackingMap<String, Integer> map1 = new TrackingMap<>();
        TrackingMap<String, Integer> map2 = new TrackingMap<>();

        // Populate both maps with the same key.
        map1.put("key", 1);
        map2.put("key", 2);

        // Access the key once in each map to generate a usage count of 1 for each.
        assertEquals(Integer.valueOf(1), map1.get("key"));
        assertEquals(Integer.valueOf(2), map2.get("key"));

        // Verify the individual usage counts before merging.
        assertThat("Initial usage count in map1 should be 1", map1.getUsageCount("key"), Matchers.is(1));
        assertThat("Initial usage count in map2 should be 1", map2.getUsageCount("key"), Matchers.is(1));

        // Merge usage statistics from map2 into map1.
        map1.informAdditionalUsage(map2);

        // After merging, the usage count in map1 should be the sum of both maps' counts (2).
        assertThat("Merged usage count in map1 should be 2", map1.getUsageCount("key"), Matchers.is(2));

        // Ensure that map2's usage count remains unchanged (still 1) after the operation.
        assertThat("Usage count in map2 should remain unchanged", map2.getUsageCount("key"), Matchers.is(1));
    }
}
