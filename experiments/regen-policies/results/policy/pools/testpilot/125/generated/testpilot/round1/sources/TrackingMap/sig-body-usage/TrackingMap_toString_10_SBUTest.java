package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#toString()} implementation.
 */
public class TrackingMap_toString_10_SBUTest {

    @Test
    public void testToString() {
        // Create a TrackingMap and populate it with deterministic order entries
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>();
        trackingMap.put("first", 1);
        trackingMap.put("second", 2);
        trackingMap.put("third", 3);

        // Build an equivalent LinkedHashMap (preserves insertion order)
        Map<String, Integer> referenceMap = new LinkedHashMap<>();
        referenceMap.put("first", 1);
        referenceMap.put("second", 2);
        referenceMap.put("third", 3);

        // Verify that toString() mirrors the internal map's toString()
        assertEquals("Initial toString() should match the underlying map",
                referenceMap.toString(),
                trackingMap.toString());

        // Modify the TrackingMap and ensure the string representation updates accordingly
        trackingMap.remove("second");
        trackingMap.put("fourth", 4);

        // Update the reference map to reflect the same changes
        referenceMap.remove("second");
        referenceMap.put("fourth", 4);

        // Verify again after mutation
        assertEquals("After modifications, toString() should still match the underlying map",
                referenceMap.toString(),
                trackingMap.toString());
    }
}
