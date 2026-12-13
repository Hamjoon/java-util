package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;

public class TrackingMap_informAdditionalUsage_18_SBDTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Prepare first TrackingMap with one read key
        Map<String, Integer> base1 = new HashMap<>();
        base1.put("alpha", 1);
        base1.put("beta", 2);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(base1);
        // Access a key to register it in tm1's readKeys
        assertEquals(Integer.valueOf(1), tm1.get("alpha"));

        // Prepare second TrackingMap with a different read key
        Map<String, Integer> base2 = new HashMap<>();
        base2.put("gamma", 3);
        base2.put("delta", 4);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(base2);
        // Access a key to register it in tm2's readKeys
        assertEquals(Integer.valueOf(4), tm2.get("delta"));

        // Inform tm1 about the additional usage from tm2
        tm1.informAdditionalUsage(tm2);

        // Use reflection to obtain the private readKeys set from tm1
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(tm1);

        // Verify that tm1 now contains both its own and tm2's read keys
        assertTrue("tm1 should contain its own read key", readKeys.contains("alpha"));
        assertTrue("tm1 should contain tm2's read key after informAdditionalUsage", readKeys.contains("delta"));
        assertEquals("readKeys should contain exactly two entries", 2, readKeys.size());
    }
}
