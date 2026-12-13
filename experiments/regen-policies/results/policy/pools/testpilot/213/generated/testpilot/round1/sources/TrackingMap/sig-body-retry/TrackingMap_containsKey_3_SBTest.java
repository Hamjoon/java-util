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
 * Tests the {@code containsKey(Object)} method of {@link TrackingMap}.
 * The test verifies both the boolean result and the side‑effect of
 * recording the accessed key in the internal {@code readKeys} set.
 */
public class TrackingMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Arrange – create a TrackingMap and populate it with a single entry.
        // TrackingMap does not have a no‑arg constructor; it expects a backing map.
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());

        tm.put("one", 1);

        // Act & Assert – key that exists.
        assertTrue("containsKey should return true for an existing key", tm.containsKey("one"));
        // Act & Assert – key that does NOT exist.
        assertFalse("containsKey should return false for a missing key", tm.containsKey("two"));

        // Verify that both keys have been recorded in the read‑keys set.
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(tm);

        assertThat("readKeys should contain both accessed keys",
                readKeys, Matchers.containsInAnyOrder("one", "two"));
    }
}
