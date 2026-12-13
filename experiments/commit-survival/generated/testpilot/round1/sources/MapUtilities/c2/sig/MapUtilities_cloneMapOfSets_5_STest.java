package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class MapUtilities_cloneMapOfSets_5_STest {

    @Test
    public void testCloneMapOfSets() {
        // ----- set up original map of sets -----
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Arrays.asList(1, 2)));
        original.put("b", new HashSet<>(Collections.singletonList(3)));

        // ----- mutable clone (deep copy) -----
        Map<String, Set<Integer>> mutableClone = MapUtilities.cloneMapOfSets(original, false);

        // verify a new map instance is returned and contents are equal
        assertNotSame("Clone should be a different map instance", original, mutableClone);
        assertEquals("Clone should contain the same entries as original", original, mutableClone);

        // verify each Set instance is also a new object (deep copy)
        for (String key : original.keySet()) {
            assertNotSame("Set for key '" + key + "' should be a different instance",
                    original.get(key), mutableClone.get(key));
        }

        // mutate original after cloning and ensure clone is unaffected
        original.get("a").add(99);
        original.put("c", new HashSet<>(Collections.singletonList(5)));

        assertFalse("Mutable clone must not contain newly added key", mutableClone.containsKey("c"));
        assertFalse("Mutable clone's set must not contain newly added element",
                mutableClone.get("a").contains(99));

        // ----- immutable clone -----
        Map<String, Set<Integer>> immutableClone = MapUtilities.cloneMapOfSets(original, true);

        // contents must still match the (now‑modified) original
        assertEquals("Immutable clone should reflect current state of original", original, immutableClone);

        // the map itself must be unmodifiable
        try {
            immutableClone.put("x", new HashSet<>());
            fail("Expected UnsupportedOperationException when modifying immutable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each set inside the map must also be unmodifiable
        for (Map.Entry<String, Set<Integer>> entry : immutableClone.entrySet()) {
            try {
                entry.getValue().add(12345);
                fail("Expected UnsupportedOperationException when modifying immutable set for key '" + entry.getKey() + "'");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // additionally, verify that the immutable structures are indeed the ones returned by Collections.unmodifiable* helpers
        assertThat("Map should be an unmodifiable view", immutableClone,
                Matchers.instanceOf(Collections.unmodifiableMap(new HashMap<>()).getClass()));
        for (Set<Integer> set : immutableClone.values()) {
            assertThat("Set should be an unmodifiable view", set,
                    Matchers.instanceOf(Collections.unmodifiableSet(new HashSet<>()).getClass()));
        }
    }
}
