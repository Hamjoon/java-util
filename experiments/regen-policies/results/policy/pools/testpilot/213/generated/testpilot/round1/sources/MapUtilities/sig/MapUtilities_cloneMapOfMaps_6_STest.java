package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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

        Map<Integer, String> inner1 = new HashMap<>();
        inner1.put(1, "one");
        inner1.put(2, "two");
        original.put("first", inner1);

        Map<Integer, String> inner2 = new HashMap<>();
        inner2.put(3, "three");
        original.put("second", inner2);

        // ----- clone with mutable flag (false) -----
        Map<String, Map<Integer, String>> mutableClone = MapUtilities.cloneMapOfMaps(original, false);

        // Verify that the outer map is a new instance
        assertNotSame("Outer map should be a new instance", original, mutableClone);
        // Verify that the outer map contains the same keys
        assertEquals("Outer map should contain same keys", original.keySet(), mutableClone.keySet());

        // Verify that each inner map is a new instance but with equal content
        for (String key : original.keySet()) {
            Map<Integer, String> origInner = original.get(key);
            Map<Integer, String> cloneInner = mutableClone.get(key);
            assertNotSame("Inner map for key '" + key + "' should be a new instance", origInner, cloneInner);
            assertEquals("Inner map for key '" + key + "' should have same entries", origInner, cloneInner);
        }

        // Mutate original inner map and ensure clone is unaffected
        original.get("first").put(99, "ninety‑nine");
        assertFalse("Clone should not see new entry added to original inner map",
                mutableClone.get("first").containsKey(99));

        // ----- clone with immutable flag (true) -----
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(original, true);

        // Outer map must be unmodifiable
        assertTrue("Outer map should be unmodifiable",
                immutableClone.getClass().getName().contains("Unmodifiable"));

        // Each inner map must also be unmodifiable
        for (Map<Integer, String> inner : immutableClone.values()) {
            assertTrue("Inner map should be unmodifiable",
                    inner.getClass().getName().contains("Unmodifiable"));
        }

        // Attempting to modify outer map should throw UnsupportedOperationException
        try {
            immutableClone.put("third", Collections.emptyMap());
            fail("Expected UnsupportedOperationException when modifying outer immutable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Attempting to modify an inner map should also throw UnsupportedOperationException
        try {
            immutableClone.get("first").put(100, "hundred");
            fail("Expected UnsupportedOperationException when modifying inner immutable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify content of immutable clone matches the (already mutated) original
        // (original now contains the extra entry 99->"ninety‑nine" in "first")
        assertEquals("Immutable clone should reflect current state of original",
                original, immutableClone);
    }
}
