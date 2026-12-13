package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 * The method should merge the {@code readKeys} set from the supplied
 * {@code TrackingMap} into the current instance.
 */
public class TrackingMap_informAdditionalUsage_18_SBTest {

    @Test
    public void testInformAdditionalUsage() {
        // Create two TrackingMap instances and populate them with data.
        TrackingMap<String, Integer> primary = new TrackingMap<>();
        TrackingMap<String, Integer> additional = new TrackingMap<>();

        primary.put("alpha", 1);
        additional.put("beta", 2);
        additional.put("gamma", 3);

        // Access keys to record them in the internal readKeys set.
        // (Assuming TrackingMap records a key when get() is called.)
        assertEquals(Integer.valueOf(1), primary.get("alpha"));
        assertEquals(Integer.valueOf(2), additional.get("beta"));
        assertEquals(Integer.valueOf(3), additional.get("gamma"));

        // Verify the internal state before merging.
        Set<String> primaryReadKeys = primary.readKeys;
        Set<String> additionalReadKeys = additional.readKeys;

        assertEquals(1, primaryReadKeys.size());
        assertTrue(primaryReadKeys.contains("alpha"));

        assertEquals(2, additionalReadKeys.size());
        assertTrue(additionalReadKeys.contains("beta"));
        assertTrue(additionalReadKeys.contains("gamma"));

        // Merge the additional usage information.
        primary.informAdditionalUsage(additional);

        // After merging, primary should contain the union of both read key sets.
        assertEquals(3, primary.readKeys.size());
        assertTrue(primary.readKeys.contains("alpha"));
        assertTrue(primary.readKeys.contains("beta"));
        assertTrue(primary.readKeys.contains("gamma"));

        // The additional map's readKeys should remain unchanged.
        assertEquals(2, additional.readKeys.size());
        assertTrue(additional.readKeys.contains("beta"));
        assertTrue(additional.readKeys.contains("gamma"));
    }
}
