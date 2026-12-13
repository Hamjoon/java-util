package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class MapUtilities_cloneMapOfMaps_6_SBTest {

    @Test
    public void testCloneMapOfMaps() {
        // ----- set up original map of maps -----
        Map<String, Map<Integer, String>> original = new LinkedHashMap<>();

        Map<Integer, String> inner1 = new LinkedHashMap<>();
        inner1.put(1, "one");
        inner1.put(2, "two");
        original.put("first", inner1);

        Map<Integer, String> inner2 = new LinkedHashMap<>();
        inner2.put(3, "three");
        original.put("second", inner2);

        // ----- mutable clone (immutable = false) -----
        Map<String, Map<Integer, String>> mutableClone = MapUtilities.cloneMapOfMaps(original, false);

        // Verify top‑level map is a different instance but has same content
        assertNotSame("Mutable clone should be a new map instance", original, mutableClone);
        assertEquals("Mutable clone should contain the same keys", original.keySet(), mutableClone.keySet());

        // Verify each inner map is a new instance with equal content
        for (String key : original.keySet()) {
            Map<Integer, String> origInner = original.get(key);
            Map<Integer, String> cloneInner = mutableClone.get(key);
            assertNotSame("Inner map for key '" + key + "' should be a new instance", origInner, cloneInner);
            assertEquals("Inner map content should be equal for key '" + key + "'", origInner, cloneInner);
        }

        // Mutate original after cloning and ensure clone is unaffected
        original.get("first").put(99, "ninety‑nine");
        original.put("third", new LinkedHashMap<>(Collections.singletonMap(4, "four")));

        assertFalse("Mutable clone must not see new entry in original outer map",
                mutableClone.containsKey("third"));
        assertFalse("Mutable clone must not see new entry in original inner map",
                mutableClone.get("first").containsKey(99));

        // Mutate clone and ensure original is unaffected
        mutableClone.get("second").put(5, "five");
        mutableClone.put("fourth", new LinkedHashMap<>(Collections.singletonMap(6, "six")));

        assertFalse("Original must not see new entry added to mutable clone outer map",
                original.containsKey("fourth"));
        assertFalse("Original must not see new entry added to mutable clone inner map",
                original.get("second").containsKey(5));

        // ----- immutable clone (immutable = true) -----
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(original, true);

        // Verify top‑level map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> immutableClone.put("newKey", new HashMap<>()));

        // Verify each inner map is unmodifiable and has the same content as the original at the time of cloning
        for (String key : original.keySet()) {
            Map<Integer, String> origInner = original.get(key);
            Map<Integer, String> immInner = immutableClone.get(key);
            assertEquals("Immutable inner map content should match original for key '" + key + "'",
                    origInner, immInner);
            assertThrows(UnsupportedOperationException.class, () -> immInner.put(0, "zero"));
        }

        // Ensure the immutable clone reflects the state of the original at cloning time (no later changes)
        original.put("fifth", new LinkedHashMap<>(Collections.singletonMap(7, "seven")));
        assertFalse("Immutable clone must not contain entries added to original after cloning",
                immutableClone.containsKey("fifth"));
    }
}
