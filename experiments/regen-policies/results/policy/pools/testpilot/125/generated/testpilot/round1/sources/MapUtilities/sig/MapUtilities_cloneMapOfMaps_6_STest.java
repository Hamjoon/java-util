package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#cloneMapOfMaps(Map, boolean)}.
 */
public class MapUtilities_cloneMapOfMaps_6_STest {

    @Test
    public void testCloneMapOfMaps() {
        // ----- set up original map of maps -----
        Map<String, Map<Integer, String>> original = new HashMap<>();

        Map<Integer, String> innerA = new HashMap<>();
        innerA.put(1, "one");
        innerA.put(2, "two");
        original.put("a", innerA);

        Map<Integer, String> innerB = new HashMap<>();
        innerB.put(3, "three");
        original.put("b", innerB);

        // ----- mutable clone (immutable = false) -----
        Map<String, Map<Integer, String>> mutableClone =
                MapUtilities.cloneMapOfMaps(original, false);

        // outer map is a different instance but equal content
        assertNotSame("Outer map should be a new instance", original, mutableClone);
        assertEquals("Outer map should have same size", original.size(), mutableClone.size());

        // each inner map should be a new instance with equal content
        for (String key : original.keySet()) {
            Map<Integer, String> origInner = original.get(key);
            Map<Integer, String> cloneInner = mutableClone.get(key);
            assertNotSame("Inner map for key '" + key + "' should be a new instance", origInner, cloneInner);
            assertEquals("Inner map content for key '" + key + "' should be equal", origInner, cloneInner);
        }

        // modifying the mutable clone must not affect the original
        mutableClone.get("a").put(99, "ninety‑nine");
        assertFalse("Original inner map must not contain the new entry",
                original.get("a").containsKey(99));
        assertTrue("Clone inner map must contain the new entry",
                mutableClone.get("a").containsKey(99));

        // ----- immutable clone (immutable = true) -----
        Map<String, Map<Integer, String>> immutableClone =
                MapUtilities.cloneMapOfMaps(original, true);

        // outer map should be unmodifiable
        try {
            immutableClone.put("c", Collections.emptyMap());
            fail("Outer map should be immutable and reject put operation");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each inner map should also be unmodifiable
        for (Map<Integer, String> inner : immutableClone.values()) {
            try {
                inner.put(0, "zero");
                fail("Inner map should be immutable and reject put operation");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // content of immutable clone must match original
        assertThat(immutableClone.keySet(), Matchers.containsInAnyOrder(original.keySet().toArray()));
        for (String key : original.keySet()) {
            assertEquals("Immutable clone inner map must equal original for key " + key,
                    original.get(key), immutableClone.get(key));
        }
    }
}
