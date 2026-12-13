package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#containsKey(Object)}.
 */
public class TrackingMap_containsKey_3_SBTest {

    /**
     * Retrieves the internal {@code readKeys} set from a {@link TrackingMap}
     * instance via reflection. This is used because the public {@code getReadKeys()}
     * accessor is not available in the version of {@code TrackingMap} under test.
     *
     * @param map the tracking map instance
     * @return the set of keys that have been read
     * @throws Exception if the reflective access fails
     */
    @SuppressWarnings("unchecked")
    private static Set<Object> getReadKeys(TrackingMap<?, ?> map) throws Exception {
        Field field = map.getClass().getDeclaredField("readKeys");
        field.setAccessible(true);
        return (Set<Object>) field.get(map);
    }

    @Test
    public void testContainsKey() throws Exception {
        // Arrange: a TrackingMap with a single entry.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);

        // Pre‑condition: no keys have been read yet.
        Set<Object> readKeysBefore = getReadKeys(map);
        assertTrue("readKeys should be empty before any read operation", readKeysBefore.isEmpty());

        // Act & Assert: key that exists.
        assertTrue("containsKey should return true for an existing key", map.containsKey("a"));
        // The key must now be recorded as read.
        Set<Object> readKeysAfterFirst = getReadKeys(map);
        assertThat("readKeys must contain the accessed key", readKeysAfterFirst,
                Matchers.hasItem("a"));

        // Act & Assert: key that does NOT exist.
        assertFalse("containsKey should return false for a missing key", map.containsKey("b"));
        // Even a missing key is recorded as read.
        Set<Object> readKeysAfterSecond = getReadKeys(map);
        assertThat("readKeys must contain both accessed keys", readKeysAfterSecond,
                Matchers.hasItems("a", "b"));
    }
}
