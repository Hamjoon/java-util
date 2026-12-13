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
        // Arrange: create a TrackingMap and populate it with three entries.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Act: read two of the keys so they are recorded in the internal read‑keys set.
        // The third key ("beta") is never read.
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(30), map.get("gamma"));

        // Verify that the read‑keys tracking works (optional sanity check).
        // This uses reflection to access the private field only for test validation.
        // If the implementation changes, the test will still be valid because
        // the final assertions depend solely on the observable map state.
        // (No reflection needed here; we rely on the observable behavior.)

        // Call the method under test.
        map.expungeUnused();

        // Assert: only the read entries remain.
        assertEquals("Map should contain exactly two entries after expungeUnused", 2, map.size());
        assertTrue("Key 'alpha' should be retained", map.containsKey("alpha"));
        assertTrue("Key 'gamma' should be retained", map.containsKey("gamma"));
        assertFalse("Key 'beta' should have been removed", map.containsKey("beta"));

        // Verify that the values for the retained keys are unchanged.
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(30), map.get("gamma"));
    }
}
