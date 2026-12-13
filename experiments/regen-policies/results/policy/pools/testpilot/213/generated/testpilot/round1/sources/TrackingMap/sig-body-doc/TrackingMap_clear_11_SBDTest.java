package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class TrackingMap_clear_11_SBDTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a TrackingMap with two entries
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);
        map.put("one", 1);
        map.put("two", 2);

        // Act: read one of the keys so that the internal read‑keys set is populated
        assertEquals(Integer.valueOf(1), map.get("one"));

        // Verify pre‑condition: map contains two entries and the read‑keys set contains the accessed key
        assertEquals(2, map.size());

        // Use reflection to inspect the private readKeys field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);
        assertEquals(1, readKeys.size());
        assertTrue(readKeys.contains("one"));

        // Act: clear the map
        map.clear();

        // Assert: the map is empty
        assertTrue(map.isEmpty());

        // Assert: the read‑keys set has been cleared as well
        Set<String> readKeysAfterClear = (Set<String>) readKeysField.get(map);
        assertTrue(readKeysAfterClear.isEmpty());
    }
}
