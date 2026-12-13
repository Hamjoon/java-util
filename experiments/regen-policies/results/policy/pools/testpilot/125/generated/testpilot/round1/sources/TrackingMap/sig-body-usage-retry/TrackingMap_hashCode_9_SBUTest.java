package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#hashCode()}.
 */
public class TrackingMap_hashCode_9_SBUTest {

    @Test
    public void testHashCode() {
        // Create a TrackingMap with an internal HashMap and populate it
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("alpha", 1);
        trackingMap.put("beta", 2);

        // Build a plain HashMap with the same entries to serve as the expected reference
        Map<String, Integer> referenceMap = new HashMap<>();
        referenceMap.putAll(trackingMap);

        // The hash codes must be equal because TrackingMap delegates to its internal map
        assertEquals("Hash code should match that of an equivalent HashMap",
                referenceMap.hashCode(), trackingMap.hashCode());

        // Modify both maps and verify the hash codes stay in sync
        trackingMap.put("gamma", 3);
        referenceMap.put("gamma", 3);
        assertEquals("Hash code should reflect added entry",
                referenceMap.hashCode(), trackingMap.hashCode());

        // Create a second TrackingMap with the same content and ensure hash codes are identical
        TrackingMap<String, Integer> anotherTrackingMap = new TrackingMap<>(new HashMap<>());
        anotherTrackingMap.putAll(trackingMap);
        assertEquals("Two TrackingMap instances with identical content must have identical hash codes",
                trackingMap.hashCode(), anotherTrackingMap.hashCode());
    }
}
