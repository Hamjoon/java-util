package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_18_SBDTest {

    @Test
    public void testInformAdditionalUsage() {
        // Create first TrackingMap and read a key from it
        Map<String, Integer> backing1 = new HashMap<>();
        backing1.put("alpha", 1);
        backing1.put("beta", 2);
        TrackingMap<String, Integer> map1 = new TrackingMap<>(backing1);
        // Access only "alpha" – this should be recorded in map1's read‑keys set
        assertEquals(Integer.valueOf(1), map1.get("alpha"));
        // Verify that map1 indeed recorded the read key
        assertTrue("map1 should have recorded key 'alpha' as read", map1.getReadKeys().contains("alpha"));
        assertFalse("map1 should not have recorded key 'beta' as read", map1.getReadKeys().contains("beta"));

        // Create a second TrackingMap with its own data but no reads yet
        Map<String, Integer> backing2 = new HashMap<>();
        backing2.put("gamma", 3);
        TrackingMap<String, Integer> map2 = new TrackingMap<>(backing2);
        // Ensure map2 has an empty read‑keys set before the inform call
        assertTrue("map2 should start with an empty read‑keys set", map2.getReadKeys().isEmpty());

        // Inform map2 about the additional usage recorded in map1
        map2.informAdditionalUsage(map1);

        // After the call, map2's read‑keys set must contain the key read in map1
        assertTrue("map2 should now contain 'alpha' after informAdditionalUsage", map2.getReadKeys().contains("alpha"));
        // It must not contain keys that were never read in map1
        assertFalse("map2 should not contain 'beta' because it was never read in map1", map2.getReadKeys().contains("beta"));
        // Existing keys in map2 that were never read should also remain absent
        assertFalse("map2 should not contain its own key 'gamma' because it was never read", map2.getReadKeys().contains("gamma"));
    }
}
