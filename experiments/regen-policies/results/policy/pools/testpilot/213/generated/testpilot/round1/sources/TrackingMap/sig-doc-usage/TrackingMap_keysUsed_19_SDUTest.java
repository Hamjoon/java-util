package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMap_keysUsed_19_SDUTest {

    @Test
    public void testKeysUsed() {
        // Prepare a simple backing map
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);
        source.put("gamma", 3);

        // Wrap it with TrackingMap
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(source);

        // No keys have been accessed yet
        assertTrue("keysUsed should be empty before any access", trackingMap.keysUsed().isEmpty());

        // Access a few keys via get() and containsKey()
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));   // access "alpha"
        assertTrue(trackingMap.containsKey("beta"));                 // access "beta"

        // Verify that only the accessed keys are reported
        Set<String> expected = new HashSet<>(Arrays.asList("alpha", "beta"));
        Set<String> actual = trackingMap.keysUsed();

        assertEquals("keysUsed should contain exactly the keys that were accessed",
                     expected, actual);

        // Accessing the same key again must not change the result
        trackingMap.get("alpha");
        assertEquals("Repeated access must not add duplicate entries",
                     expected, trackingMap.keysUsed());

        // Ensure that a key that was never accessed is not reported
        assertFalse("Unaccessed key should not appear in keysUsed",
                    trackingMap.keysUsed().contains("gamma"));
    }
}
