package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_cloneMapOfMaps_6_SBTest {

    @Test
    public void testCloneMapOfMaps() {
        // ----- set up original map of maps -----
        Map<String, Map<Integer, String>> original = new LinkedHashMap<>();

        Map<Integer, String> innerA = new LinkedHashMap<>();
        innerA.put(1, "one");
        innerA.put(2, "two");
        original.put("a", innerA);

        Map<Integer, String> innerB = new LinkedHashMap<>();
        innerB.put(3, "three");
        original.put("b", innerB);

        // ----- mutable clone -----
        Map<String, Map<Integer, String>> mutableClone = MapUtilities.cloneMapOfMaps(original, false);

        // Verify outer map is a new instance and contains the same keys
        assertNotSame("Outer map should be a new instance", original, mutableClone);
        assertEquals("Outer map should contain same keys", original.keySet(), mutableClone.keySet());

        // Verify each inner map is a new instance with equal content
        for (String key : original.keySet()) {
            Map<Integer, String> origInner = original.get(key);
            Map<Integer, String> cloneInner = mutableClone.get(key);
            assertNotSame("Inner map for key '" + key + "' should be a new instance", origInner, cloneInner);
            assertEquals("Inner map content should be equal for key '" + key + "'", origInner, cloneInner);
        }

        // Mutate original and ensure clone is unaffected
        original.get("a").put(99, "ninety‑nine");
        assertFalse("Clone should not see new entry added to original", mutableClone.get("a").containsKey(99));

        // Mutate clone and ensure original is unaffected
        mutableClone.get("b").put(88, "eighty‑eight");
        assertFalse("Original should not see new entry added to clone", original.get("b").containsKey(88));

        // ----- immutable clone -----
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(original, true);

        // Verify outer map is unmodifiable
        try {
            immutableClone.put("c", new LinkedHashMap<>());
            fail("Outer immutable map should throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify inner maps are unmodifiable and contain the snapshot of original at clone time
        for (String key : original.keySet()) {
            Map<Integer, String> snapshot = original.get(key);
            Map<Integer, String> immutableInner = immutableClone.get(key);
            assertEquals("Immutable inner map should match snapshot for key '" + key + "'", snapshot, immutableInner);
            try {
                immutableInner.put(777, "seven‑seven‑seven");
                fail("Inner immutable map should throw UnsupportedOperationException on put");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // Verify that further changes to the original ARE reflected in the immutable clone
        // (the inner maps are unmodifiable wrappers around the original inner maps)
        original.get("a").put(100, "hundred");
        assertTrue("Immutable clone should reflect changes made to original after cloning",
                immutableClone.get("a").containsKey(100));
    }
}
