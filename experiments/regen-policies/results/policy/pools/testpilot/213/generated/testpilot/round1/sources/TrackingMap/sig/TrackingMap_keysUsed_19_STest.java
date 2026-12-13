package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests the {@code keysUsed()} method of {@link TrackingMap}.
 */
public class TrackingMap_keysUsed_19_STest {

    @Test
    public void testKeysUsed() {
        // Create a TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map – each put should be recorded as a "used" key
        map.put("alpha", 1);
        map.put("beta", 2);

        // Access some keys via different operations
        map.get("alpha");               // existing key
        map.containsKey("beta");        // existing key
        map.get("gamma");               // non‑existent key – still counts as used

        // Retrieve the set of keys that have been used
        Set<String> usedKeys = map.keysUsed();

        // Verify that the set contains exactly the keys we have interacted with
        assertThat("The keysUsed set should contain exactly the accessed keys",
                usedKeys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Additional sanity check: size should be 3
        assertEquals("There should be three distinct used keys", 3, usedKeys.size());
    }
}
