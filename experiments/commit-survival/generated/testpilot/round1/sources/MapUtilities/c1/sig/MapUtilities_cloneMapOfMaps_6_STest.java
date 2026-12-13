package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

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

        // ----- clone with mutable inner maps -----
        Map<String, Map<Integer, String>> mutableClone = MapUtilities.cloneMapOfMaps(original, false);

        // The outer map must be a new instance
        assertNotSame("Outer map should be a new instance", original, mutableClone);
        // Same size and same keys
        assertEquals(original.size(), mutableClone.size());
        assertThat(mutableClone.keySet(), containsInAnyOrder("first", "second"));

        // Each inner map must be a new instance but contain equal entries
        for (String key : original.keySet()) {
            Map<Integer, String> origInner = original.get(key);
            Map<Integer, String> cloneInner = mutableClone.get(key);
            assertNotSame("Inner map for key '" + key + "' should be a new instance", origInner, cloneInner);
            assertEquals("Inner map contents must be equal for key '" + key + "'", origInner, cloneInner);
        }

        // Mutating the original after cloning must NOT affect the clone
        original.get("first").put(99, "ninety‑nine");
        assertFalse("Clone must not see changes made to original after cloning",
                mutableClone.get("first").containsKey(99));

        // ----- clone with immutable inner maps -----
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(original, true);

        // Outer map is still a new instance
        assertNotSame("Outer map should be a new instance (immutable case)", original, immutableClone);
        // Inner maps must be unmodifiable
        for (Map<Integer, String> inner : immutableClone.values()) {
            assertTrue("Inner map should be unmodifiable",
                    inner.getClass().getName().contains("Unmodifiable"));
            try {
                inner.put(0, "zero");
                fail("Expected UnsupportedOperationException when modifying an immutable inner map");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // Verify that the immutable clone still reflects the state of the original at clone time
        assertEquals("Immutable clone must contain the same entries as original at clone time",
                original, immutableClone);
    }
}
