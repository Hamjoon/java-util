package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code clear()} method of {@link TrackingMap}.
 * The test verifies that both the underlying map and the internal
 * set of read keys are emptied after the call.
 */
public class TrackingMap_clear_11_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a TrackingMap with a couple of entries
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);
        map.put("one", 1);
        map.put("two", 2);

        // Act: read a key so that the internal read‑keys collection is populated
        assertEquals(Integer.valueOf(1), map.get("one"));

        // Use reflection to obtain the private readKeys field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Verify that the read‑keys set contains the accessed key
        assertEquals(1, readKeys.size());
        assertTrue(readKeys.contains("one"));

        // Act: clear the map
        map.clear();

        // Assert: the map is empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // Assert: the internal read‑keys collection has been cleared as well
        @SuppressWarnings("unchecked")
        Set<String> readKeysAfterClear = (Set<String>) readKeysField.get(map);
        assertTrue(readKeysAfterClear.isEmpty());
    }
}
