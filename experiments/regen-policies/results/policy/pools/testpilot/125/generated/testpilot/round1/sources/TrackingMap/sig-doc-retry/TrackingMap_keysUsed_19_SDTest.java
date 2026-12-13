package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;
import java.util.HashMap;

/**
 * Tests the {@link TrackingMap#keysUsed()} method.
 */
public class TrackingMap_keysUsed_19_SDTest {

    @Test
    public void testKeysUsed() {
        // Arrange: create a TrackingMap and populate it with three entries.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Act: access two of the keys via get() and containsKey().
        assertEquals(Integer.valueOf(1), map.get("a"));          // access "a"
        assertTrue(map.containsKey("b"));                       // access "b"
        // Do NOT access "c".

        // Retrieve the set of keys that have been used.
        Set<String> usedKeys = map.keysUsed();

        // Assert: the set contains exactly the accessed keys and no others.
        assertThat("keysUsed should contain exactly the accessed keys",
                usedKeys, Matchers.containsInAnyOrder("a", "b"));
        assertThat("keysUsed should not contain keys that were never accessed",
                usedKeys, Matchers.not(Matchers.hasItem("c")));

        // Additional sanity check: the set should be mutable only via the map,
        // i.e., further accesses are reflected.
        map.get("c"); // now access "c"
        assertThat("After accessing 'c', keysUsed should include it",
                map.keysUsed(), Matchers.hasItem("c"));
    }
}
