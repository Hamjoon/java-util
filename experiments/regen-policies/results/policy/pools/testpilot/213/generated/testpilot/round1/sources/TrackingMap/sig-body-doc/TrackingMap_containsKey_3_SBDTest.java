package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Set;

public class TrackingMap_containsKey_3_SBDTest {

    @Test
    public void testContainsKey() throws Exception {
        // Arrange – create a TrackingMap and populate it with two entries
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Helper to read the private readKeys set via reflection
        Set<?> readKeys = getReadKeys(map);
        assertTrue("readKeys should be empty before any call", readKeys.isEmpty());

        // Act – query an existing key
        assertTrue("containsKey should return true for an existing key", map.containsKey("one"));

        // Assert – the key is recorded as read
        readKeys = getReadKeys(map);
        assertThat(readKeys, Matchers.hasItem("one"));
        assertEquals("Only one key should have been recorded as read", 1, readKeys.size());

        // Act – query a non‑existing key
        assertFalse("containsKey should return false for a missing key", map.containsKey("three"));

        // Assert – the missing key is still recorded as read
        readKeys = getReadKeys(map);
        assertThat(readKeys, Matchers.hasItems("one", "three"));
        assertEquals("Two keys should now be recorded as read", 2, readKeys.size());

        // Act – query a null key (map does not contain null)
        assertFalse("containsKey should return false for null when not present", map.containsKey(null));

        // Assert – null is also recorded as read
        readKeys = getReadKeys(map);
        assertThat(readKeys, Matchers.hasItem(null));
        assertEquals("Three keys (including null) should be recorded as read", 3, readKeys.size());
    }

    /**
     * Uses reflection to obtain the private {@code readKeys} field from a TrackingMap instance.
     */
    @SuppressWarnings("unchecked")
    private static Set<?> getReadKeys(TrackingMap<?, ?> map) throws Exception {
        Field field = TrackingMap.class.getDeclaredField("readKeys");
        field.setAccessible(true);
        return (Set<?>) field.get(map);
    }
}
