package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll(Map<? extends K, ? extends V>)} method of {@link TrackingMap}.
 */
public class TrackingMap_putAll_4_STest {

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void testPutAll() {
        // -----------------------------------------------------------------
        // 1. Set up a TrackingMap with some initial data and clear its tracking
        // -----------------------------------------------------------------
        TrackingMap trackingMap = new TrackingMap();               // raw type – TrackingMap is not generic in this version
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        // reset tracking so that only the operations performed after this point are recorded
        trackingMap.clearTracking();

        // -----------------------------------------------------------------
        // 2. Prepare a source map that contains:
        //    - a key that already exists with a different value (should be marked as changed)
        //    - a brand‑new key (should be marked as added)
        // -----------------------------------------------------------------
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 20); // existing key, new value
        source.put("c", 3);  // brand‑new key

        // -----------------------------------------------------------------
        // 3. Invoke putAll
        // -----------------------------------------------------------------
        trackingMap.putAll(source);

        // -----------------------------------------------------------------
        // 4. Verify the resulting contents of the TrackingMap
        // -----------------------------------------------------------------
        assertEquals("Value for key 'a' should remain unchanged", Integer.valueOf(1), trackingMap.get("a"));
        assertEquals("Value for key 'b' should be updated by putAll", Integer.valueOf(20), trackingMap.get("b"));
        assertEquals("Value for key 'c' should be added by putAll", Integer.valueOf(3), trackingMap.get("c"));
        assertEquals("Map size should be 3 after putAll", 3, trackingMap.size());

        // -----------------------------------------------------------------
        // 5. Verify the tracking information
        // -----------------------------------------------------------------
        // Added entries – only the brand‑new key
        Map added = trackingMap.getAddedEntries();   // method name in this version
        assertEquals("Exactly one entry should be recorded as added", 1, added.size());
        assertTrue("Key 'c' should be recorded as added", added.containsKey("c"));
        assertEquals("Added entry for 'c' should have the correct value", Integer.valueOf(3), added.get("c"));

        // Changed entries – only the key whose value was altered
        Map changed = trackingMap.getChangedEntries(); // method name in this version
        assertEquals("Exactly one entry should be recorded as changed", 1, changed.size());
        assertTrue("Key 'b' should be recorded as changed", changed.containsKey("b"));
        assertEquals("Changed entry for 'b' should have the new value", Integer.valueOf(20), changed.get("b"));

        // Removed entries – none in this scenario
        Map removed = trackingMap.getRemovedEntries(); // method name in this version
        assertTrue("No entries should be recorded as removed", removed.isEmpty());

        // The map should be marked dirty because modifications occurred
        assertTrue("TrackingMap should be dirty after putAll", trackingMap.isDirty());
    }
}
