package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_hashCode_9_SDTest {

    @Test
    public void testHashCode() {
        // Create two TrackingMap instances with the same entries but inserted in different order
        TrackingMap<String, Integer> map1 = new TrackingMap<>(new HashMap<>());
        map1.put("alpha", 1);
        map1.put("beta", 2);
        map1.put("gamma", 3);

        TrackingMap<String, Integer> map2 = new TrackingMap<>(new HashMap<>());
        map2.put("gamma", 3);
        map2.put("alpha", 1);
        map2.put("beta", 2);

        // The hash codes must be equal because the maps are equal (same key‑value pairs)
        assertEquals("Hash codes should be equal for maps with identical contents",
                map1.hashCode(), map2.hashCode());

        // Hash code must be stable across multiple invocations on the same instance
        int firstHash = map1.hashCode();
        int secondHash = map1.hashCode();
        assertEquals("Hash code should be consistent across calls", firstHash, secondHash);

        // Changing the map should change its hash code
        map2.put("delta", 4);
        assertNotEquals("Hash code should change after the map is modified",
                map1.hashCode(), map2.hashCode());

        // Removing an entry should revert the hash code to the original value
        map2.remove("delta");
        assertEquals("Hash code should return to original after removal of the added entry",
                map1.hashCode(), map2.hashCode());
    }
}
