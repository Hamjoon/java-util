package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

public class TrackingMap_hashCode_9_STest {

    @Test
    public void testHashCode() {
        // Create two TrackingMap instances with identical contents.
        // TrackingMap does not provide a zero‑argument constructor, so we
        // initialise it with an empty backing map.
        TrackingMap<String, Integer> map1 = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        map1.put("a", 1);
        map1.put("b", 2);

        TrackingMap<String, Integer> map2 = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        map2.put("a", 1);
        map2.put("b", 2);

        // Their hash codes must be equal.
        assertEquals("Hash codes should be equal for maps with the same entries",
                map1.hashCode(), map2.hashCode());

        // Changing one map must change its hash code.
        map2.put("c", 3);
        assertNotEquals("Hash code should change after the map is modified",
                map1.hashCode(), map2.hashCode());

        // Hash code must be stable across multiple invocations when the map is unchanged.
        int firstHash = map1.hashCode();
        int secondHash = map1.hashCode();
        assertEquals("Hash code should be consistent across calls on an unchanged map",
                firstHash, secondHash);
    }
}
