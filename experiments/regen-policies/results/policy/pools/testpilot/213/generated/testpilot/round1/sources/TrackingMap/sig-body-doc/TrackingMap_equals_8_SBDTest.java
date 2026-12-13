package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_equals_8_SBDTest {

    @Test
    public void testEquals() {
        // Create a backing map with some entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);

        // TrackingMap wraps the backing map
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // 1. Equality with another Map that has the same entries
        Map<String, Integer> sameContent = new HashMap<>();
        sameContent.put("alpha", 1);
        sameContent.put("beta", 2);
        assertTrue("TrackingMap should be equal to a Map with identical entries", trackingMap.equals(sameContent));

        // 2. Equality with itself
        assertTrue("TrackingMap should be equal to itself", trackingMap.equals(trackingMap));

        // 3. Inequality with a Map that has different entries
        Map<String, Integer> differentContent = new HashMap<>();
        differentContent.put("alpha", 1);
        differentContent.put("gamma", 3);
        assertFalse("TrackingMap should not be equal to a Map with different entries", trackingMap.equals(differentContent));

        // 4. Inequality with null
        assertFalse("TrackingMap should not be equal to null", trackingMap.equals(null));

        // 5. Inequality with an object that is not a Map
        assertFalse("TrackingMap should not be equal to a non‑Map object", trackingMap.equals("not a map"));
    }
}
