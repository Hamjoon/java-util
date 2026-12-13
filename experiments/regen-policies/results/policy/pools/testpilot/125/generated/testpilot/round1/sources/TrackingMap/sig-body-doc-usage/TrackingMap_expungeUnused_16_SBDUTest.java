package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_SBDUTest {

    @Test
    public void testExpungeUnused() {
        // -------------------------------------------------
        // Scenario 1: No keys are accessed – everything should be removed.
        // -------------------------------------------------
        Map<String, Integer> baseMap1 = new HashMap<>();
        baseMap1.put("alpha", 1);
        baseMap1.put("beta", 2);
        baseMap1.put("gamma", 3);

        TrackingMap<String, Integer> tracker1 = new TrackingMap<>(baseMap1);
        // No get() or containsKey() calls here.
        tracker1.expungeUnused();

        // The underlying map should now be empty.
        assertTrue("All entries should be removed when none are accessed",
                tracker1.getWrappedMap().isEmpty());

        // -------------------------------------------------
        // Scenario 2: Some keys are accessed – only accessed keys remain.
        // -------------------------------------------------
        Map<String, Integer> baseMap2 = new HashMap<>();
        baseMap2.put("one", 1);
        baseMap2.put("two", 2);
        baseMap2.put("three", 3);
        baseMap2.put("four", 4);

        TrackingMap<String, Integer> tracker2 = new TrackingMap<>(baseMap2);

        // Access a subset of keys via get() and containsKey()
        assertEquals(Integer.valueOf(1), tracker2.get("one"));          // accessed via get()
        assertTrue(tracker2.containsKey("two"));                       // accessed via containsKey()
        // "three" and "four" are never accessed.

        tracker2.expungeUnused();

        Map<String, Integer> remaining = tracker2.getWrappedMap();

        // Verify that only the accessed keys are still present.
        assertEquals("Exactly two entries should remain after expungeUnused", 2, remaining.size());
        assertTrue("Key 'one' should remain after expungeUnused", remaining.containsKey("one"));
        assertTrue("Key 'two' should remain after expungeUnused", remaining.containsKey("two"));
        assertFalse("Key 'three' should have been removed", remaining.containsKey("three"));
        assertFalse("Key 'four' should have been removed", remaining.containsKey("four"));

        // Verify that the values are unchanged.
        assertEquals(Integer.valueOf(1), remaining.get("one"));
        assertEquals(Integer.valueOf(2), remaining.get("two"));
    }
}
