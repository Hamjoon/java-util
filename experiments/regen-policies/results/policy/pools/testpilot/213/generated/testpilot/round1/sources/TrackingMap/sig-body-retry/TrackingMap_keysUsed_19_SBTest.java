package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#keysUsed()}.
 */
public class TrackingMap_keysUsed_19_SBTest {

    @Test
    public void testKeysUsed() {
        // Create a TrackingMap backed by a regular HashMap and populate it with three entries.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Access two of the keys using different read operations.
        assertEquals(Integer.valueOf(1), map.get("a"));          // read via get()
        assertTrue(map.containsKey("b"));                       // read via containsKey()

        // The third key is deliberately left untouched.
        // Verify that keysUsed reports only the accessed keys.
        Set<String> usedKeys = map.keysUsed();
        assertEquals("Exactly two keys should be reported as used", 2, usedKeys.size());
        assertTrue("Key 'a' should be reported as used", usedKeys.contains("a"));
        assertTrue("Key 'b' should be reported as used", usedKeys.contains("b"));
        assertFalse("Key 'c' should NOT be reported as used yet", usedKeys.contains("c"));

        // Access the remaining key and verify that the set updates accordingly.
        assertEquals(Integer.valueOf(3), map.get("c"));
        Set<String> updatedUsedKeys = map.keysUsed();
        assertEquals("All three keys should now be reported as used", 3, updatedUsedKeys.size());
        assertTrue(updatedUsedKeys.contains("c"));
    }
}
