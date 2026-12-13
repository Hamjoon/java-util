package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code informAdditionalUsage(Collection<K>)} method of {@link TrackingMap}.
 * The test verifies that the supplied collection of keys is merged into the map's
 * internal set of accessed (read) keys.
 */
public class TrackingMap_informAdditionalUsage_17_SBDTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a TrackingMap, populate it and read a few keys so
        // that the internal read‑keys set is not empty.
        // --------------------------------------------------------------------
        // TrackingMap does not have a zero‑argument constructor; it requires a
        // backing map.  We supply a plain HashMap instance.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Access two keys – this should add them to the internal read‑keys set.
        map.get("one");
        map.get("two");

        // --------------------------------------------------------------------
        // Act – inform the map about additional usage coming from another source.
        // --------------------------------------------------------------------
        List<String> additional = Arrays.asList("two", "four", "five"); // "two" is already read
        map.informAdditionalUsage(additional);

        // --------------------------------------------------------------------
        // Assert – the internal read‑keys set must contain the original reads
        // plus the new keys, without duplicates.
        // --------------------------------------------------------------------
        // Use reflection to obtain the private readKeys field.
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Expected set: "one", "two", "four", "five"
        Set<String> expected = new HashSet<>(Arrays.asList("one", "two", "four", "five"));
        assertEquals("The read‑keys set should contain the original and additional keys",
                     expected, readKeys);
    }
}
