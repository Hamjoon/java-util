package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

public class MapUtilities_cloneMapOfMaps_6_STest {

    @Test
    public void testCloneMapOfMaps() {
        // ----- set up original map of maps -----
        Map<String, Map<Integer, String>> original = new HashMap<>();

        Map<Integer, String> inner1 = new HashMap<>();
        inner1.put(1, "one");
        inner1.put(2, "two");
        original.put("first", inner1);

        Map<Integer, String> inner2 = new HashMap<>();
        inner2.put(3, "three");
        original.put("second", inner2);

        // ----- test mutable clone -----
        Map<String, Map<Integer, String>> mutableClone = MapUtilities.cloneMapOfMaps(original, false);

        // clone must be a different instance
        assertNotSame("Clone map should be a different instance", original, mutableClone);
        // but contain the same keys
        assertEquals("Clone map should contain same keys", original.keySet(), mutableClone.keySet());

        // each inner map must be a different instance but equal in content
        for (String key : original.keySet()) {
            Map<Integer, String> origInner = original.get(key);
            Map<Integer, String> cloneInner = mutableClone.get(key);
            assertNotSame("Inner map for key '" + key + "' should be a different instance", origInner, cloneInner);
            assertEquals("Inner map for key '" + key + "' should be equal in content", origInner, cloneInner);
        }

        // modifying original inner map must not affect clone
        original.get("first").put(99, "ninety‑nine");
        assertFalse("Clone should not see modifications to original inner map",
                mutableClone.get("first").containsKey(99));

        // ----- test immutable clone -----
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(original, true);

        // top‑level map must be unmodifiable
        try {
            immutableClone.put("third", Collections.emptyMap());
            fail("Top‑level immutable clone should throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each inner map must also be unmodifiable
        for (Map<Integer, String> inner : immutableClone.values()) {
            try {
                inner.put(0, "zero");
                fail("Inner immutable map should throw UnsupportedOperationException on put");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // ensure content is still correct
        assertEquals("Immutable clone should retain original content", original.keySet(), immutableClone.keySet());
        for (String key : original.keySet()) {
            assertEquals("Immutable inner map content must match original",
                    original.get(key), immutableClone.get(key));
        }
    }
}
