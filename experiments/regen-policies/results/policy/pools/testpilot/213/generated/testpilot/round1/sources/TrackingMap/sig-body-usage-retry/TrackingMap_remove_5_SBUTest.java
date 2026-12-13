package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests the {@link TrackingMap#remove(Object)} method.
 * Verifies that the entry is removed from the underlying map,
 * that the method returns the previous value,
 * and that the key is also removed from the internal read‑keys tracking set.
 */
public class TrackingMap_remove_5_SBUTest {

    @Test
    public void testRemove() throws Exception {
        // Arrange – create a map with a known entry and read it once
        // TrackingMap does not have a no‑arg constructor, so we supply an empty backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 42);
        map.put("beta", 7);

        // Access the key to make sure it is recorded in the read‑keys set
        assertEquals(Integer.valueOf(42), map.get("alpha"));

        // Use reflection to obtain the (package‑private) readKeys set
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Object> readKeys = (Set<Object>) readKeysField.get(map);

        // Pre‑condition: the read‑keys set must contain the key we just read
        assertTrue("readKeys should contain 'alpha' before removal", readKeys.contains("alpha"));
        // 'beta' has not been read, so it must not be present
        assertFalse("readKeys should not contain 'beta' before removal (even if not read yet)",
                readKeys.contains("beta"));

        // Act – remove the key
        Integer removedValue = map.remove("alpha");

        // Assert – correct value returned
        assertEquals("remove should return the previous value", Integer.valueOf(42), removedValue);

        // Assert – key no longer present in the map
        assertFalse("map should no longer contain the removed key", map.containsKey("alpha"));
        assertNull("get after removal should return null", map.get("alpha"));

        // Assert – key removed from the read‑keys tracking set
        assertFalse("readKeys should no longer contain the removed key", readKeys.contains("alpha"));

        // Act – remove a non‑existent key
        Integer missing = map.remove("gamma");

        // Assert – null is returned and map state unchanged
        assertNull("remove of absent key should return null", missing);
        assertEquals("map size should be unchanged after removing absent key", 1, map.size());
    }
}
