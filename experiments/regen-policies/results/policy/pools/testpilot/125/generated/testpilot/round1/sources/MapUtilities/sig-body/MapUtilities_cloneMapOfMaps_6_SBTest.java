package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#cloneMapOfMaps(Map, boolean)}.
 */
public class MapUtilities_cloneMapOfMaps_6_SBTest {

    @Test
    public void testCloneMapOfMaps() {
        // ----- set up original map of maps -----
        Map<String, Map<Integer, String>> original = new LinkedHashMap<>();

        Map<Integer, String> innerA = new LinkedHashMap<>();
        innerA.put(1, "one");
        innerA.put(2, "two");

        Map<Integer, String> innerB = new LinkedHashMap<>();
        innerB.put(3, "three");

        original.put("a", innerA);
        original.put("b", innerB);

        // ----- mutable clone (immutable = false) -----
        Map<String, Map<Integer, String>> mutableClone = MapUtilities.cloneMapOfMaps(original, false);

        // outer map is a new instance
        assertNotSame("Outer map should be a new instance", original, mutableClone);
        assertEquals("Outer map size should be preserved", original.size(), mutableClone.size());
        assertTrue("All keys must be present", mutableClone.keySet().containsAll(original.keySet()));

        // each inner map is a new instance with equal content
        for (String key : original.keySet()) {
            Map<Integer, String> origInner = original.get(key);
            Map<Integer, String> cloneInner = mutableClone.get(key);
            assertNotSame("Inner map for key '" + key + "' should be a new instance", origInner, cloneInner);
            assertEquals("Inner map content for key '" + key + "' should be equal", origInner, cloneInner);
        }

        // modifications to the mutable clone must not affect the original
        mutableClone.get("a").put(99, "ninety‑nine");
        assertFalse("Original inner map must not see changes made to clone", original.get("a").containsKey(99));

        // modifications to the original must not affect the mutable clone
        original.get("b").put(100, "hundred");
        assertFalse("Mutable clone must not see changes made to original", mutableClone.get("b").containsKey(100));

        // ----- immutable clone (immutable = true) -----
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(original, true);

        // outer map should be unmodifiable
        assertThat("Outer map should be an unmodifiable view",
                immutableClone, Matchers.instanceOf(Collections.unmodifiableMap(Collections.emptyMap()).getClass()));
        try {
            immutableClone.put("c", new LinkedHashMap<>());
            fail("Expected UnsupportedOperationException when modifying outer immutable map");
        } catch (UnsupportedOperationException ignored) {
        }

        // each inner map should be an unmodifiable view
        for (Map<Integer, String> inner : immutableClone.values()) {
            assertThat("Inner map should be an unmodifiable view",
                    inner, Matchers.instanceOf(Collections.unmodifiableMap(Collections.emptyMap()).getClass()));
            try {
                inner.put(0, "zero");
                fail("Expected UnsupportedOperationException when modifying inner immutable map");
            } catch (UnsupportedOperationException ignored) {
            }
        }
    }
}
