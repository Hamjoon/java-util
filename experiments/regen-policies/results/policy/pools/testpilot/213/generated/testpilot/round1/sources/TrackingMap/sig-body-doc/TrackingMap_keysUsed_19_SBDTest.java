package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;

/**
 * Tests the {@link TrackingMap#keysUsed()} method.
 */
public class TrackingMap_keysUsed_19_SBDTest {

    @Test
    public void testKeysUsed() {
        // Create a TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);

        // No keys have been accessed yet
        assertTrue("keysUsed should be empty before any access", map.keysUsed().isEmpty());

        // Access a key via get()
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertThat("keysUsed should contain only 'x' after get('x')",
                map.keysUsed(), Matchers.containsInAnyOrder("x"));

        // Access another key via containsKey()
        assertTrue(map.containsKey("y"));
        assertThat("keysUsed should contain 'x' and 'y' after containsKey('y')",
                map.keysUsed(), Matchers.containsInAnyOrder("x", "y"));

        // Access a missing key (should still be recorded)
        assertNull(map.get("missing"));
        assertThat("keysUsed should also contain the missing key after get('missing')",
                map.keysUsed(), Matchers.containsInAnyOrder("x", "y", "missing"));

        // Verify that the set returned is live – further accesses are reflected
        map.containsKey("z");
        assertThat("keysUsed should now include 'z' as well",
                map.keysUsed(), Matchers.containsInAnyOrder("x", "y", "missing", "z"));
    }
}
