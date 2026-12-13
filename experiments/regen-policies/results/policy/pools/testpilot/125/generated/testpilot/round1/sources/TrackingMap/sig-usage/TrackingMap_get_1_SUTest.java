package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code get(Object)} method of {@link TrackingMap}.
 * The test verifies that:
 * <ul>
 *   <li>The correct value is returned for an existing key.</li>
 *   <li>Calling {@code get} marks the entry as “used” so it is not removed by {@code expungeUnused()}.</li>
 *   <li>Calling {@code get} with a missing key returns {@code null} and does not affect tracking.</li>
 * </ul>
 */
public class TrackingMap_get_1_SUTest {

    @Test
    public void testGet() {
        // -----------------------------------------------------------------
        // Arrange – create a backing map with two entries and wrap it.
        // -----------------------------------------------------------------
        Map<String, String> backing = new HashMap<>();
        backing.put("first", "ONE");
        backing.put("second", "TWO");

        TrackingMap<String, String> tracker = new TrackingMap<>(backing);

        // -----------------------------------------------------------------
        // Act – retrieve the value for an existing key.
        // -----------------------------------------------------------------
        String value = tracker.get("first");

        // -----------------------------------------------------------------
        // Assert – the returned value is correct.
        // -----------------------------------------------------------------
        assertEquals("ONE", value);

        // -----------------------------------------------------------------
        // Act – request a non‑existent key.
        // -----------------------------------------------------------------
        String missing = tracker.get("missing");

        // -----------------------------------------------------------------
        // Assert – the result is null and the map's tracking state is unchanged.
        // -----------------------------------------------------------------
        assertNull(missing);

        // -----------------------------------------------------------------
        // Act – expunge entries that have never been accessed.
        // -----------------------------------------------------------------
        tracker.expungeUnused();

        // -----------------------------------------------------------------
        // Assert – the accessed entry ("first") is still present,
        //           the never‑accessed entry ("second") has been removed.
        // -----------------------------------------------------------------
        assertTrue("Entry 'first' should remain after expungeUnused()", tracker.containsKey("first"));
        assertFalse("Entry 'second' should have been removed by expungeUnused()", tracker.containsKey("second"));

        // -----------------------------------------------------------------
        // Additional sanity check – the underlying map reflects the same state.
        // -----------------------------------------------------------------
        assertTrue(backing.containsKey("first"));
        assertFalse(backing.containsKey("second"));
    }
}
