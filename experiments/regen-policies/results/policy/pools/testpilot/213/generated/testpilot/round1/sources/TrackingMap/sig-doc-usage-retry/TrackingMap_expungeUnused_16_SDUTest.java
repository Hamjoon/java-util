package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;

public class TrackingMap_expungeUnused_16_SDUTest {

    @Test
    public void testExpungeUnused() {
        // Arrange: create a backing map with three entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Wrap it with TrackingMap
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act: access two of the three entries (via get and containsKey)
        assertEquals(Integer.valueOf(1), tracker.get("a"));          // marks "a" as used
        assertTrue(tracker.containsKey("b"));                       // marks "b" as used
        // Do NOT touch "c"

        // Call expungeUnused to remove entries never accessed
        tracker.expungeUnused();

        // Assert: backing map now contains only the accessed entries
        Map<String, Integer> after = tracker.getWrappedMap();
        assertEquals(2, after.size());
        assertTrue(after.containsKey("a"));
        assertTrue(after.containsKey("b"));
        assertFalse(after.containsKey("c"));

        // The removed entry should return null on get
        assertNull(tracker.get("c"));

        // The set of used keys reported by the tracker should contain exactly "a" and "b"
        Set<String> usedKeys = tracker.keysUsed();
        assertEquals(2, usedKeys.size());
        assertTrue(usedKeys.containsAll(Arrays.asList("a", "b")));
        // Optional: keep the Hamcrest style check for readability
        assertThat(usedKeys, Matchers.containsInAnyOrder("a", "b"));
    }
}
