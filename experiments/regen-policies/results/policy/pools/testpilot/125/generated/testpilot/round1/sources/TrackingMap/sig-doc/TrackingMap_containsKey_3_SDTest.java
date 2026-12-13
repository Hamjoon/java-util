package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#containsKey(Object)}.
 * Verifies that the method returns the correct boolean result and that
 * a successful lookup marks the key as accessed while an unsuccessful
 * lookup does not.
 */
public class TrackingMap_containsKey_3_SDTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a TrackingMap and populate it with two entries.
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("alpha", 1);
        map.put("beta",  2);

        // Act & Assert: a key that is not present should return false.
        assertFalse("containsKey should return false for missing key", map.containsKey("gamma"));

        // The missing key must not be recorded as accessed.
        Set<String> accessedAfterMiss = map.getAccessedKeys();
        assertFalse("Missing key must not be recorded as accessed", accessedAfterMiss.contains("gamma"));

        // Act & Assert: a key that is present should return true.
        assertTrue("containsKey should return true for existing key", map.containsKey("alpha"));

        // The successfully accessed key must now appear in the accessed‑keys set.
        Set<String> accessedAfterHit = map.getAccessedKeys();
        assertTrue("Existing key must be recorded as accessed after containsKey", accessedAfterHit.contains("alpha"));

        // The other existing key that has not been queried must still be absent from the accessed set.
        assertFalse("Other keys must not be marked accessed until queried", accessedAfterHit.contains("beta"));
    }
}
