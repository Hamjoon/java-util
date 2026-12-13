package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 * The method should merge the {@code readKeys} set from the supplied
 * {@code TrackingMap} into the current instance.
 */
public class TrackingMap_informAdditionalUsage_18_SBTest {

    /**
     * Helper that uses reflection to obtain the private {@code readKeys}
     * field from a {@link TrackingMap} instance.
     */
    @SuppressWarnings("unchecked")
    private static Set<String> getReadKeys(TrackingMap<?, ?> map) throws Exception {
        Field f = TrackingMap.class.getDeclaredField("readKeys");
        f.setAccessible(true);
        return (Set<String>) f.get(map);
    }

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Create two TrackingMap instances and populate them with data.
        TrackingMap<String, Integer> primary = new TrackingMap<String, Integer>();
        TrackingMap<String, Integer> additional = new TrackingMap<String, Integer>();

        primary.put("alpha", 1);
        additional.put("beta", 2);
        additional.put("gamma", 3);

        // Access keys to record them in the internal readKeys set.
        // (Assuming TrackingMap records a key when get() is called.)
        assertEquals(Integer.valueOf(1), primary.get("alpha"));
        assertEquals(Integer.valueOf(2), additional.get("beta"));
        assertEquals(Integer.valueOf(3), additional.get("gamma"));

        // Verify the internal state before merging.
        Set<String> primaryReadKeys = getReadKeys(primary);
        Set<String> additionalReadKeys = getReadKeys(additional);

        assertEquals(1, primaryReadKeys.size());
        assertTrue(primaryReadKeys.contains("alpha"));

        assertEquals(2, additionalReadKeys.size());
        assertTrue(additionalReadKeys.contains("beta"));
        assertTrue(additionalReadKeys.contains("gamma"));

        // Merge the additional usage information.
        primary.informAdditionalUsage(additional);

        // After merging, primary should contain the union of both read key sets.
        Set<String> mergedReadKeys = getReadKeys(primary);
        assertEquals(3, mergedReadKeys.size());
        assertTrue(mergedReadKeys.contains("alpha"));
        assertTrue(mergedReadKeys.contains("beta"));
        assertTrue(mergedReadKeys.contains("gamma"));

        // The additional map's readKeys should remain unchanged.
        Set<String> unchangedAdditionalReadKeys = getReadKeys(additional);
        assertEquals(2, unchangedAdditionalReadKeys.size());
        assertTrue(unchangedAdditionalReadKeys.contains("beta"));
        assertTrue(unchangedAdditionalReadKeys.contains("gamma"));
    }
}
