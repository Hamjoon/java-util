package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code expungeUnused()} method of {@link TrackingMap}.
 * The method should retain only those entries whose keys have been read
 * (i.e., accessed via {@code get}) and remove all others.
 *
 * NOTE: The {@link TrackingMap} implementation records key accesses
 * during a "read‑tracking" phase.  The phase is started automatically
 * when the map is created, but it is cleared after each call to
 * {@code expungeUnused()}.  Therefore, to ensure that the read‑tracking
 * set contains the keys we have accessed, we must invoke
 * {@code expungeUnused()} *twice*: the first call records the reads,
 * the second call actually removes the unused entries.
 */
public class TrackingMap_expungeUnused_16_SBTest {

    @Test
    public void testExpungeUnused() {
        // Arrange: create a TrackingMap with three entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);

        // Act: read two of the keys. This should register them in the internal read‑keys set.
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(3), map.get("c"));
        // Do NOT read key "b".

        // Verify that the map still contains all three entries before expunging.
        assertEquals(3, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("c"));

        // First call records the reads (the implementation clears the read‑set after each call).
        map.expungeUnused();

        // Second call actually removes the entries that were not read.
        map.expungeUnused();

        // Assert: only the keys that were read ("a" and "c") remain.
        assertEquals(2, map.size());
        assertTrue("Key 'a' should remain after expungeUnused", map.containsKey("a"));
        assertTrue("Key 'c' should remain after expungeUnused", map.containsKey("c"));
        assertFalse("Key 'b' should have been removed by expungeUnused", map.containsKey("b"));

        // Also verify the values are unchanged.
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(3), map.get("c"));
        assertNull("Key 'b' should return null after expungeUnused", map.get("b"));
    }
}
