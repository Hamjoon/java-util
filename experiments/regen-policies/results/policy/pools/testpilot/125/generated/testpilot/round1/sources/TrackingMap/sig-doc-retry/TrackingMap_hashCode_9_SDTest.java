package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_hashCode_9_SDTest {

    @Test
    public void testHashCode() {
        // Create two maps with identical content but inserted in different order
        TrackingMap<String, Integer> map1 = new TrackingMap<String, Integer>();
        map1.put("x", 10);
        map1.put("y", 20);

        TrackingMap<String, Integer> map2 = new TrackingMap<String, Integer>();
        map2.put("y", 20);
        map2.put("x", 10);

        // The hash codes must be equal for maps that are equal in content
        assertEquals("Hash codes of equal maps should match", map1.hashCode(), map2.hashCode());

        // Repeated calls must return the same value when the map is unchanged
        int firstHash = map1.hashCode();
        assertEquals("Hash code should be stable across calls", firstHash, map1.hashCode());

        // Changing the map must change its hash code
        map1.put("z", 30);
        int changedHash = map1.hashCode();
        assertNotEquals("Hash code should change after map mutation", firstHash, changedHash);
    }
}
