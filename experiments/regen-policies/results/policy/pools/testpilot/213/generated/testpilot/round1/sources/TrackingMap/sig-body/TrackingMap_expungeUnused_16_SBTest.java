package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests the {@code expungeUnused()} method of {@link TrackingMap}.
 * The method should retain only those entries whose keys have been read
 * (i.e., accessed via {@code get}) and remove all others.
 */
public class TrackingMap_expungeUnused_16_SBTest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap and populate it with three entries.
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", "A");
        map.put("beta",  "B");
        map.put("gamma", "C");

        // Access only two of the keys – this should register them in the internal read‑keys set.
        assertEquals("A", map.get("alpha"));
        assertEquals("C", map.get("gamma"));

        // At this point the map still contains all three entries.
        assertEquals(3, map.size());
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("beta"));
        assertTrue(map.containsKey("gamma"));

        // Invoke the method under test.
        map.expungeUnused();

        // After expungeUnused only the keys that were read should remain.
        assertEquals(2, map.size());
        assertTrue("Key 'alpha' should have been retained", map.containsKey("alpha"));
        assertTrue("Key 'gamma' should have been retained", map.containsKey("gamma"));
        assertFalse("Key 'beta' should have been removed", map.containsKey("beta"));

        // Verify that the values for the retained keys are unchanged.
        assertEquals("A", map.get("alpha"));
        assertEquals("C", map.get("gamma"));
    }
}
