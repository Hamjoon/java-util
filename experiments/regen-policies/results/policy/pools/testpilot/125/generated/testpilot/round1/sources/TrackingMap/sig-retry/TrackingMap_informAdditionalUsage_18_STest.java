package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests the {@code informAdditionalUsage(TrackingMap<K,V>)} method of {@link TrackingMap}.
 * The test verifies that usage statistics for overlapping keys are merged correctly
 * while the underlying map entries remain unchanged.
 */
public class TrackingMap_informAdditionalUsage_18_STest {

    @SuppressWarnings("unchecked")
    private static <K> Map<K, Integer> getUsageMap(TrackingMap<K, ?> map) throws Exception {
        Field usageField = TrackingMap.class.getDeclaredField("usage");
        usageField.setAccessible(true);
        return (Map<K, Integer>) usageField.get(map);
    }

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // ----- Set up first TrackingMap (primary) -----
        TrackingMap<String, Integer> primary = new TrackingMap<>(new HashMap<>());
        primary.put("x", 1);
        primary.put("y", 2);
        // Access "x" once to create a usage entry of 1
        primary.get("x");

        // ----- Set up second TrackingMap (additional) -----
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.put("x", 99);   // same key as in primary, different value
        additional.put("z", 3);
        // Access "x" twice to create a usage entry of 2
        additional.get("x");
        additional.get("x");
        // Access "z" once
        additional.get("z");

        // ----- Capture usage maps before informing -----
        Map<String, Integer> primaryUsageBefore = getUsageMap(primary);
        Map<String, Integer> additionalUsage = getUsageMap(additional);

        // Verify initial usage counts
        assertEquals(Integer.valueOf(1), primaryUsageBefore.get("x"));
        assertNull(primaryUsageBefore.get("z"));
        assertEquals(Integer.valueOf(2), additionalUsage.get("x"));
        assertEquals(Integer.valueOf(1), additionalUsage.get("z"));

        // ----- Invoke the method under test -----
        primary.informAdditionalUsage(additional);

        // ----- Capture usage map after informing -----
        Map<String, Integer> primaryUsageAfter = getUsageMap(primary);

        // The usage for overlapping key "x" should be the sum of both maps (1 + 2 = 3)
        assertEquals(Integer.valueOf(3), primaryUsageAfter.get("x"));

        // Non‑overlapping key "z" should now be present with its usage from the additional map
        assertEquals(Integer.valueOf(1), primaryUsageAfter.get("z"));

        // Existing keys that were not in the additional map retain their original usage
        assertEquals(Integer.valueOf(2), primaryUsageAfter.get("y"));

        // The underlying map entries must remain unchanged (value for "x" stays as in primary)
        assertEquals(Integer.valueOf(1), primary.get("x"));
        assertEquals(Integer.valueOf(2), primary.get("y"));
        // "z" was not originally in primary, so it should still be absent as a value entry
        assertNull(primary.get("z"));
    }
}
