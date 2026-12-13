package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#containsKey(Object)}.
 */
public class TrackingMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: a TrackingMap with a single entry.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);

        // Pre‑condition: no keys have been read yet.
        assertTrue("readKeys should be empty before any read operation", map.getReadKeys().isEmpty());

        // Act & Assert: key that exists.
        assertTrue("containsKey should return true for an existing key", map.containsKey("a"));
        // The key must now be recorded as read.
        assertThat("readKeys must contain the accessed key", map.getReadKeys(), Matchers.hasItem("a"));

        // Act & Assert: key that does NOT exist.
        assertFalse("containsKey should return false for a missing key", map.containsKey("b"));
        // Even a missing key is recorded as read.
        assertThat("readKeys must contain both accessed keys", map.getReadKeys(),
                Matchers.hasItems("a", "b"));
    }
}
