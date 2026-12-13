package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 *
 * The original test used a non‑existent {@code getReadKeys()} method.
 * This version accesses the internal {@code readKeys} set via reflection,
 * which works regardless of the visibility of the tracking data.
 */
public class TrackingMap_informAdditionalUsage_18_SBDTest {

    /**
     * Retrieves the internal set of keys that have been read from the given {@link TrackingMap}.
     *
     * @param map the tracking map
     * @param <K> the key type
     * @return the set of read keys (may be empty but never {@code null})
     */
    @SuppressWarnings("unchecked")
    private static <K> Set<K> readKeysOf(TrackingMap<K, ?> map) {
        try {
            Field field = TrackingMap.class.getDeclaredField("readKeys");
            field.setAccessible(true);
            return (Set<K>) field.get(map);
        } catch (NoSuchFieldException e) {
            // If the field name changes in a future version, fail fast with a clear message.
            throw new AssertionError("TrackingMap no longer contains a field named 'readKeys'", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access the 'readKeys' field of TrackingMap", e);
        }
    }

    @Test
    public void testInformAdditionalUsage() {
        // -----------------------------------------------------------------
        // 1. Create first TrackingMap and read a key from it
        // -----------------------------------------------------------------
        Map<String, Integer> backing1 = new HashMap<>();
        backing1.put("alpha", 1);
        backing1.put("beta", 2);
        TrackingMap<String, Integer> map1 = new TrackingMap<>(backing1);

        // Access only "alpha" – this should be recorded in map1's read‑keys set
        assertEquals(Integer.valueOf(1), map1.get("alpha"));

        // Verify that map1 indeed recorded the read key
        Set<String> readKeys1 = readKeysOf(map1);
        assertTrue("map1 should have recorded key 'alpha' as read", readKeys1.contains("alpha"));
        assertFalse("map1 should not have recorded key 'beta' as read", readKeys1.contains("beta"));

        // -----------------------------------------------------------------
        // 2. Create a second TrackingMap with its own data but no reads yet
        // -----------------------------------------------------------------
        Map<String, Integer> backing2 = new HashMap<>();
        backing2.put("gamma", 3);
        TrackingMap<String, Integer> map2 = new TrackingMap<>(backing2);

        // Ensure map2 has an empty read‑keys set before the inform call
        Set<String> readKeys2Before = readKeysOf(map2);
        assertTrue("map2 should start with an empty read‑keys set", readKeys2Before.isEmpty());

        // -----------------------------------------------------------------
        // 3. Inform map2 about the additional usage recorded in map1
        // -----------------------------------------------------------------
        map2.informAdditionalUsage(map1);

        // After the call, map2's read‑keys set must contain the key read in map1
        Set<String> readKeys2After = readKeysOf(map2);
        assertTrue("map2 should now contain 'alpha' after informAdditionalUsage", readKeys2After.contains("alpha"));
        // It must not contain keys that were never read in map1
        assertFalse("map2 should not contain 'beta' because it was never read in map1", readKeys2After.contains("beta"));
        // Existing keys in map2 that were never read should also remain absent
        assertFalse("map2 should not contain its own key 'gamma' because it was never read", readKeys2After.contains("gamma"));
    }
}
