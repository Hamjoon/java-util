package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#keysUsed()}.
 */
public class TrackingMap_keysUsed_19_SBTest {

    @Test
    public void testKeysUsed() {
        // Arrange: create a TrackingMap backed by a regular HashMap and populate it.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Act: read a subset of the keys.
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // Assert: keysUsed should contain only the keys that were read.
        Set<String> usedKeys = map.keysUsed();
        assertThat(usedKeys, Matchers.containsInAnyOrder("a", "c"));
        assertFalse("Key 'b' should not be reported as used yet", usedKeys.contains("b"));

        // Act: read another key.
        assertEquals(Integer.valueOf(2), map.get("b"));

        // Assert: keysUsed now includes the newly read key.
        Set<String> updatedUsedKeys = map.keysUsed();
        assertThat(updatedUsedKeys, Matchers.containsInAnyOrder("a", "b", "c"));
    }
}
