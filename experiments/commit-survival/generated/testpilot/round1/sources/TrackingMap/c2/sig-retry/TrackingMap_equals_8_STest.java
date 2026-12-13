package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link TrackingMap}.
 */
public class TrackingMap_equals_8_STest {

    @Test
    public void testEquals() {
        // --- basic equality with identical content ---
        // TrackingMap does not have a no‑arg constructor that can be used with the diamond operator,
        // so we create it by wrapping an empty HashMap.
        TrackingMap<String, Integer> map1 = new TrackingMap<>(new HashMap<>());
        map1.put("alpha", 1);
        map1.put("beta", 2);

        TrackingMap<String, Integer> map2 = new TrackingMap<>(new HashMap<>());
        map2.put("alpha", 1);
        map2.put("beta", 2);

        // reflexive
        assertTrue("A map must be equal to itself", map1.equals(map1));

        // symmetric and content‑based
        assertTrue("Maps with identical entries must be equal (map1 vs map2)", map1.equals(map2));
        assertTrue("Maps with identical entries must be equal (map2 vs map1)", map2.equals(map1));

        // --- inequality with different content ---
        map2.put("gamma", 3);
        assertFalse("Maps differing by an extra entry must not be equal", map1.equals(map2));
        assertFalse("Maps differing by an extra entry must not be equal (reverse)", map2.equals(map1));

        // remove the extra entry to restore equality
        map2.remove("gamma");
        assertTrue("After removing the extra entry the maps should be equal again", map1.equals(map2));

        // --- comparison with null and unrelated types ---
        assertFalse("A map must not be equal to null", map1.equals(null));
        assertFalse("A map must not be equal to an object of a different class", map1.equals("not a map"));

        // --- comparison with a plain java.util.Map having the same entries ---
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("alpha", 1);
        plainMap.put("beta", 2);
        assertTrue("TrackingMap should be equal to a regular Map with the same entries", map1.equals(plainMap));
        assertTrue("Regular Map should be equal to TrackingMap with the same entries", plainMap.equals(map1));

        // --- ensure that mutation after equality breaks the contract ---
        map1.put("delta", 4);
        assertFalse("After mutating one map, equality must reflect the change", map1.equals(map2));
    }
}
