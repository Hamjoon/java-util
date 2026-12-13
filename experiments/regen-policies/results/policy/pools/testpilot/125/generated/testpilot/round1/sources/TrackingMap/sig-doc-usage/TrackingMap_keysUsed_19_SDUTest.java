package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#keysUsed()}.
 */
public class TrackingMap_keysUsed_19_SDUTest {

    @Test
    public void testKeysUsed() {
        // Prepare a backing map with three entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        // Wrap it with TrackingMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(source);

        // No access yet → keysUsed should be empty.
        assertTrue("keysUsed should be empty before any access", trackingMap.keysUsed().isEmpty());

        // Access key "a" via get().
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));
        Set<String> afterFirstGet = trackingMap.keysUsed();
        assertEquals("Only key 'a' should be recorded after first get", 1, afterFirstGet.size());
        assertTrue("Key 'a' must be present after get", afterFirstGet.contains("a"));

        // Access key "b" via containsKey().
        assertTrue(trackingMap.containsKey("b"));
        Set<String> afterContains = trackingMap.keysUsed();
        assertEquals("Keys 'a' and 'b' should be recorded after containsKey", 2, afterContains.size());
        assertThat("keysUsed should contain exactly 'a' and 'b'",
                afterContains, Matchers.containsInAnyOrder("a", "b"));

        // Access key "a" again – the set size must stay the same.
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));
        Set<String> afterSecondGet = trackingMap.keysUsed();
        assertEquals("Repeated access of the same key must not change the set size",
                2, afterSecondGet.size());
        assertThat("keysUsed should still contain exactly 'a' and 'b'",
                afterSecondGet, Matchers.containsInAnyOrder("a", "b"));

        // Access a key that does not exist – it is still considered accessed.
        assertNull(trackingMap.get("d"));
        Set<String> afterMissingGet = trackingMap.keysUsed();
        assertEquals("Accessing a missing key should add it to the set", 3, afterMissingGet.size());
        assertTrue("Missing key 'd' must be recorded", afterMissingGet.contains("d"));
    }
}
