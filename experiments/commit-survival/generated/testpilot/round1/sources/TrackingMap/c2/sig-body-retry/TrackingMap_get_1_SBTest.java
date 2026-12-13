package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Set;

/**
 * Fixed test for {@link TrackingMap#get(Object)}.
 * <p>
 * The original test failed because {@code TrackingMap} does not have a no‑arg
 * constructor, so the diamond operator could not infer the generic types.
 * The class provides a constructor that accepts an existing {@code Map}
 * instance to be wrapped.  By supplying a new {@code HashMap} we obtain a
 * concrete {@code TrackingMap} that can be used in the test.
 * </p>
 */
public class TrackingMap_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create a TrackingMap backed by a plain HashMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);

        // Act: retrieve an existing key
        Integer value = map.get("alpha");

        // Assert: the correct value is returned
        assertEquals(Integer.valueOf(1), value);

        // Use reflection to inspect the private readKeys collection
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // The readKeys set should contain the accessed key
        assertTrue("readKeys should contain 'alpha' after get()", readKeys.contains("alpha"));

        // Act: retrieve a non‑existent key
        Integer missing = map.get("gamma");

        // Assert: null is returned for missing keys
        assertNull(missing);

        // The readKeys set should also contain the missing key after the call
        assertTrue("readKeys should contain 'gamma' after get()", readKeys.contains("gamma"));
    }
}
