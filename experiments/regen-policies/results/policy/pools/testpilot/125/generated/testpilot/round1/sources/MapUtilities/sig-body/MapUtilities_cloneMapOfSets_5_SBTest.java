package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class MapUtilities_cloneMapOfSets_5_SBTest {

    @Test
    public void testCloneMapOfSets() {
        // ----- set up original mutable map of sets -----
        Map<String, Set<Integer>> original = new HashMap<>();
        Set<Integer> setA = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> setB = new HashSet<>(Arrays.asList(4, 5));
        original.put("A", setA);
        original.put("B", setB);

        // ----- mutable clone (immutable = false) -----
        Map<String, Set<Integer>> mutableClone = MapUtilities.cloneMapOfSets(original, false);

        // Verify a new map instance is returned
        assertNotSame("Clone should be a different map instance", original, mutableClone);
        // Verify the map contains the same keys
        assertThat(mutableClone.keySet(), Matchers.containsInAnyOrder("A", "B"));
        // Verify each set is a new instance (not the same as original)
        assertNotSame("Set for key A should be a new instance", setA, mutableClone.get("A"));
        assertNotSame("Set for key B should be a new instance", setB, mutableClone.get("B"));
        // Verify contents are equal
        assertEquals(setA, mutableClone.get("A"));
        assertEquals(setB, mutableClone.get("B"));

        // Mutate original and ensure clone is unaffected
        setA.add(99);
        setB.remove(4);
        assertFalse("Clone's set A should not contain 99 after original is modified",
                mutableClone.get("A").contains(99));
        assertTrue("Clone's set B should still contain 4 after original is modified",
                mutableClone.get("B").contains(4));

        // Mutate clone and ensure original is unaffected
        mutableClone.get("A").add(100);
        assertFalse("Original set A should not contain 100 after clone is modified",
                original.get("A").contains(100));

        // ----- immutable clone (immutable = true) -----
        Map<String, Set<Integer>> immutableClone = MapUtilities.cloneMapOfSets(original, true);

        // Verify the map itself is unmodifiable
        try {
            immutableClone.put("C", new HashSet<>());
            fail("Expected UnsupportedOperationException when modifying immutable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify each set is an unmodifiable view of the original set
        Set<Integer> immSetA = immutableClone.get("A");
        Set<Integer> immSetB = immutableClone.get("B");
        assertTrue("Immutable set A should be unmodifiable", isUnmodifiable(immSetA));
        assertTrue("Immutable set B should be unmodifiable", isUnmodifiable(immSetB));

        // Since the unmodifiable set wraps the original, changes to original are reflected
        original.get("A").add(777);
        assertTrue("Immutable view should reflect change made to original set A",
                immutableClone.get("A").contains(777));

        // Attempt to modify the unmodifiable set directly should fail
        try {
            immSetA.add(888);
            fail("Expected UnsupportedOperationException when adding to immutable set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /** Helper that attempts to add an element to a set to determine if it is unmodifiable. */
    private static boolean isUnmodifiable(Set<?> set) {
        try {
            //noinspection unchecked
            ((Set<Object>) set).add(new Object());
            return false; // add succeeded, so it's modifiable
        } catch (UnsupportedOperationException e) {
            return true; // expected for unmodifiable sets
        }
    }
}
