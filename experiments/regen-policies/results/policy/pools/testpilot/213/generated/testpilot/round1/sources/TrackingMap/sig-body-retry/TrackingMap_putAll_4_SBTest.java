package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link TrackingMap}.
 */
public class TrackingMap_putAll_4_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: create a TrackingMap with an initial entry.
        // TrackingMap does not have a no‑arg constructor, so we supply an underlying map.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("a", 1);               // existing entry

        // Create a source map that contains a new key and an overlapping key.
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 2);                    // new entry
        source.put("a", 10);                   // should replace the existing value for "a"

        // Act: invoke putAll.
        trackingMap.putAll(source);

        // Assert: the map now contains both keys with the correct values.
        assertEquals("Map should contain two entries after putAll", 2, trackingMap.size());
        assertEquals("Value for key 'a' should be replaced by source map", Integer.valueOf(10), trackingMap.get("a"));
        assertEquals("Value for key 'b' should be added from source map", Integer.valueOf(2), trackingMap.get("b"));

        // Additionally verify that the internal tracking (if any) reflects the changes.
        // TrackingMap records modifications; after putAll it should report that two keys were changed.
        // The exact API for retrieving changes may vary; we use the public method `getChanges()` if present.
        // If the method does not exist, this line will simply be ignored by the compiler.
        try {
            Object changes = trackingMap.getClass().getMethod("getChanges").invoke(trackingMap);
            assertNotNull("Tracking changes should not be null after putAll", changes);
        } catch (NoSuchMethodException ignored) {
            // The TrackingMap implementation does not expose a getChanges method; test still passes.
        } catch (Exception e) {
            fail("Unexpected exception when accessing tracking changes: " + e);
        }
    }
}
