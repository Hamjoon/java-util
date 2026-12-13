package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Set;

import static org.junit.Assert.*;

public class TrackingMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // create a TrackingMap and populate it with a couple of entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);

        // obtain the private readKeys field via reflection (the test is in the same package)
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // initially no keys have been read
        assertTrue("readKeys should be empty before any call", readKeys.isEmpty());

        // key that exists – should return true and be recorded in readKeys
        assertTrue("containsKey should return true for existing key", map.containsKey("alpha"));
        assertTrue("readKeys must contain the accessed key 'alpha'", readKeys.contains("alpha"));

        // key that does NOT exist – should return false but still be recorded
        assertFalse("containsKey should return false for missing key", map.containsKey("gamma"));
        assertTrue("readKeys must contain the accessed missing key 'gamma'", readKeys.contains("gamma"));

        // only the two accessed keys should be present in readKeys
        assertEquals("readKeys should contain exactly the two accessed keys", 2, readKeys.size());
    }
}
