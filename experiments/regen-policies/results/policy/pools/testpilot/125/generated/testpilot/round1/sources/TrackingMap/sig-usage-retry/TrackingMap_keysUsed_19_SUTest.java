package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link TrackingMap#keysUsed()} method.
 */
public class TrackingMap_keysUsed_19_SUTest {

    @Test
    public void testKeysUsed() {
        // Prepare a backing map with three entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Wrap it with TrackingMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Initially no keys should be reported as used.
        Set<String> initiallyUsed = trackingMap.keysUsed();
        assertTrue("Initially keysUsed should be empty", initiallyUsed.isEmpty());

        // Access a couple of keys via different map operations.
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));          // get() should record "a"
        assertTrue(trackingMap.containsKey("b"));                       // containsKey() should record "b"

        // Verify that only the accessed keys are reported.
        Set<String> usedAfterAccess = trackingMap.keysUsed();
        assertThat("keysUsed should contain exactly the accessed keys",
                usedAfterAccess, Matchers.containsInAnyOrder("a", "b"));
        assertFalse("keysUsed should not contain an unaccessed key",
                usedAfterAccess.contains("c"));

        // Re‑invoke keysUsed without further accesses – the set must stay the same.
        Set<String> usedAgain = trackingMap.keysUsed();
        assertThat("Repeated call to keysUsed must return the same content",
                usedAgain, Matchers.containsInAnyOrder("a", "b"));

        // Ensure that modifications to the returned set do NOT affect the internal state.
        // The contract of TrackingMap does not guarantee an unmodifiable view,
        // but it must protect its own tracking data.
        Set<String> snapshotBefore = new HashSet<>(usedAgain);
        usedAgain.add("c"); // may succeed – we only care that the map's tracking is unchanged

        Set<String> afterModification = trackingMap.keysUsed();
        assertEquals("Modifying the returned set must not change the map's internal tracking",
                snapshotBefore, afterModification);
    }
}
