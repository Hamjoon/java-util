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
 * Tests the {@code keysUsed()} method of {@link TrackingMap}.
 */
public class TrackingMap_keysUsed_19_SBDTest {

    @Test
    public void testKeysUsed() {
        // Prepare a backing map with three entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Wrap the backing map with a TrackingMap.
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        // No keys have been read yet.
        assertTrue("Initially keysUsed should be empty", tm.keysUsed().isEmpty());

        // Access some keys via get() and containsKey().
        assertEquals(Integer.valueOf(1), tm.get("a"));          // read key "a"
        assertTrue(tm.containsKey("b"));                       // read key "b"
        assertNull(tm.get("d"));                               // read a non‑existent key "d"

        // Verify that keysUsed reports exactly the keys that were read.
        Set<String> used = tm.keysUsed();
        assertThat("keysUsed should contain exactly the accessed keys",
                used, Matchers.containsInAnyOrder("a", "b", "d"));
    }
}
