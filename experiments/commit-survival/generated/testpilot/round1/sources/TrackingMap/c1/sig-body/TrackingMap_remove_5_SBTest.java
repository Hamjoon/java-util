package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class TrackingMap_remove_5_SBTest {

    @Test
    public void testRemove() throws Exception {
        // Arrange: create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Access the private readKeys set via reflection
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Act: read a key to ensure it is recorded in readKeys
        Integer valueA = map.get("a");
        assertEquals(Integer.valueOf(1), valueA);
        assertTrue("readKeys should contain 'a' after get()", readKeys.contains("a"));

        // Act: remove the key
        Integer removed = map.remove("a");

        // Assert: remove returns the previous value
        assertEquals(Integer.valueOf(1), removed);

        // Assert: the key is no longer present in the map
        assertFalse("Map should no longer contain key 'a' after removal", map.containsKey("a"));
        assertEquals("Map size should be 1 after removal", 1, map.size());

        // Assert: readKeys no longer contains the removed key
        assertFalse("readKeys should not contain 'a' after removal", readKeys.contains("a"));
    }
}
