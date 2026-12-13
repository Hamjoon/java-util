package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#putAll(Map)}.
 */
public class SealableNavigableMap_putAll_38_SBTest {

    @Test
    public void testPutAll() {
        // Create a SealableNavigableMap (backed by a TreeMap for deterministic ordering)
        // Explicit type arguments are required because the constructor does not support the diamond operator.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>(new TreeMap<>());

        // Populate the map with an initial entry
        map.put("a", 1);

        // Prepare a source map to be merged via putAll
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 2);
        source.put("c", 3);

        // Verify normal putAll works when the map is not sealed
        map.putAll(source);
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
        assertEquals(3, map.size());

        // Seal the map – further modifications should be prohibited
        map.seal();

        // Attempt to putAll after sealing; expect IllegalStateException
        Map<String, Integer> afterSeal = Collections.singletonMap("d", 4);
        try {
            map.putAll(afterSeal);
            fail("Expected IllegalStateException when calling putAll on a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }

        // Ensure the map content has not changed after the failed putAll
        assertNull(map.get("d"));
        assertEquals(3, map.size());
    }
}
