package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#equals(Object)}.
 */
public class TrackingMap_equals_8_STest {

    @Test
    public void testEquals() {
        // TrackingMap does not provide a no‑arg constructor; it requires a backing map.
        // Initialise the maps with an empty HashMap as the underlying storage.
        TrackingMap<String, Integer> map1 = new TrackingMap<>(new HashMap<String, Integer>());
        TrackingMap<String, Integer> map2 = new TrackingMap<>(new HashMap<String, Integer>());

        map1.put("alpha", 1);
        map1.put("beta", 2);
        map2.put("alpha", 1);
        map2.put("beta", 2);

        // Reflexive
        assertTrue("A map must be equal to itself", map1.equals(map1));

        // Symmetric and content‑based equality
        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        assertTrue("Equality must be symmetric", map2.equals(map1));

        // Equality must return false for null
        assertFalse("Map must not be equal to null", map1.equals(null));

        // Equality must return false for a different type
        HashMap<String, Integer> plainMap = new HashMap<>();
        plainMap.put("alpha", 1);
        plainMap.put("beta", 2);
        assertFalse("Map must not be equal to a different class even if contents match", map1.equals(plainMap));

        // Changing the content of one map must break equality
        map2.put("gamma", 3);
        assertFalse("Maps with different entries must not be equal", map1.equals(map2));

        // Restoring identical content must re‑establish equality
        map2.clear();
        map2.putAll(map1);
        assertTrue("Maps become equal again after having identical entries", map1.equals(map2));
    }
}
