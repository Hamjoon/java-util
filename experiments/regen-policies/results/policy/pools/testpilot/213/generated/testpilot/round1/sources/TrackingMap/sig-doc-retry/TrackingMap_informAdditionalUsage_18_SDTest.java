package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 *
 * The original test used {@code getKeysUsed()} and {@code getReadKeys()}, which are not
 * present in the current version of {@link TrackingMap}.  To keep the intent of the
 * test while remaining compatible with the available API, the test now accesses the
 * internal tracking sets via reflection.  This approach works because the test class
 * resides in the same package as {@link TrackingMap}, allowing it to reach package‑private
 * fields.
 */
public class TrackingMap_informAdditionalUsage_18_SDTest {

    /**
     * Helper that extracts a {@code Set<String>} field from a {@link TrackingMap}
     * instance via reflection.
     *
     * @param map       the tracking map instance
     * @param fieldName the exact name of the field to retrieve
     * @return the set stored in the requested field
     * @throws Exception if the field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private Set<String> getTrackingSet(TrackingMap<?, ?> map, String fieldName) throws Exception {
        Field f = TrackingMap.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (Set<String>) f.get(map);
    }

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Primary TrackingMap – starts empty and will receive usage information.
        Map<String, Integer> primaryBacking = new HashMap<>();
        TrackingMap<String, Integer> primary = new TrackingMap<>(primaryBacking);

        // Secondary TrackingMap – we will "use" some of its keys.
        Map<String, Integer> secondaryBacking = new HashMap<>();
        TrackingMap<String, Integer> secondary = new TrackingMap<>(secondaryBacking);

        // Populate the secondary map.
        secondary.put("alpha", 1);
        secondary.put("beta", 2);
        secondary.put("gamma", 3);

        // Access a subset of keys – this should mark them as "used".
        assertEquals(Integer.valueOf(1), secondary.get("alpha"));
        assertTrue(secondary.containsKey("beta")); // also marks "beta" as used
        // Do NOT touch "gamma" – it should remain unused.

        // Transfer the usage information to the primary map.
        primary.informAdditionalUsage(secondary);

        // Verify that the primary map now reports the transferred used keys.
        Set<String> usedKeys = getTrackingSet(primary, "keysUsed");   // internal set tracking used keys
        assertTrue("Primary map should contain transferred used key 'alpha'", usedKeys.contains("alpha"));
        assertTrue("Primary map should contain transferred used key 'beta'", usedKeys.contains("beta"));
        assertFalse("Primary map should NOT contain unused key 'gamma'", usedKeys.contains("gamma"));

        // The read‑keys view should also reflect the transferred keys.
        Set<String> readKeys = getTrackingSet(primary, "readKeys");   // internal set tracking read keys
        assertThat(readKeys, Matchers.hasItems("alpha", "beta"));
        assertThat(readKeys, Matchers.not(Matchers.hasItem("gamma")));
    }
}
