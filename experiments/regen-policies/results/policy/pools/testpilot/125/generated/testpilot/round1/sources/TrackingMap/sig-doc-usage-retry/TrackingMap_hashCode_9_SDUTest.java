package com.cedarsoftware.util;

import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_hashCode_9_SDUTest {

    @Test
    public void testHashCode() {
        // Create two TrackingMap instances with identical contents but inserted in different order
        TrackingMap<String, Integer> mapA = new TrackingMap<>(new HashMap<>());
        mapA.put("alpha", 1);
        mapA.put("beta", 2);
        mapA.put("gamma", 3);

        TrackingMap<String, Integer> mapB = new TrackingMap<>(new HashMap<>());
        mapB.put("gamma", 3);
        mapB.put("alpha", 1);
        mapB.put("beta", 2);

        // Hash codes must be equal for maps that are equal
        assertEquals("Hash codes should match for equal maps", mapA.hashCode(), mapB.hashCode());

        // The hash code must be stable across multiple invocations
        int firstHash = mapA.hashCode();
        int secondHash = mapA.hashCode();
        assertEquals("Hash code should be stable across calls", firstHash, secondHash);

        // Changing the content of a map must change its hash code
        mapB.put("delta", 4);
        assertNotEquals("Hash code should change after map mutation", mapA.hashCode(), mapB.hashCode());

        // Removing an entry also changes the hash code
        mapA.remove("beta");
        assertNotEquals("Hash code should change after removal", mapA.hashCode(), mapB.hashCode());

        // Two empty TrackingMap instances should have the same hash code
        TrackingMap<String, Integer> empty1 = new TrackingMap<>(new HashMap<>());
        TrackingMap<String, Integer> empty2 = new TrackingMap<>(new HashMap<>());
        assertEquals("Empty maps should have identical hash codes", empty1.hashCode(), empty2.hashCode());
    }
}
