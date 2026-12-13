package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_cloneMapOfSets_5_STest {

    @Test
    public void testCloneMapOfSets() {
        // ----- set up original map of sets -----
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Arrays.asList(1, 2)));
        original.put("b", new HashSet<>(Collections.singletonList(3)));

        // ----- clone with immutable = false (mutable clone) -----
        Map<String, Set<Integer>> mutableClone = MapUtilities.cloneMapOfSets(original, false);

        // Verify that the clone has the same content as the original
        assertEquals("Clone should be equal to original", original, mutableClone);
        assertNotSame("Clone map instance should be different", original, mutableClone);
        assertNotSame("Clone set instances should be different",
                original.get("a"), mutableClone.get("a"));
        assertNotSame("Clone set instances should be different",
                original.get("b"), mutableClone.get("b"));

        // Modify original after cloning and ensure clone is unaffected
        original.get("a").add(4);
        original.put("c", new HashSet<>(Arrays.asList(5, 6)));

        assertFalse("Mutable clone should not contain newly added element 4",
                mutableClone.get("a").contains(4));
        assertFalse("Mutable clone should not contain newly added key 'c'",
                mutableClone.containsKey("c"));

        // Modify mutable clone and ensure original is unaffected
        mutableClone.get("b").remove(3);
        mutableClone.put("d", new HashSet<>(Collections.singletonList(7)));

        assertTrue("Original should still contain element 3 in set for key 'b'",
                original.get("b").contains(3));
        assertFalse("Original should not contain newly added key 'd'",
                original.containsKey("d"));

        // ----- clone with immutable = true (unmodifiable clone) -----
        Map<String, Set<Integer>> immutableClone = MapUtilities.cloneMapOfSets(original, true);

        // The map itself must be unmodifiable
        try {
            immutableClone.put("x", new HashSet<>());
            fail("Expected UnsupportedOperationException when modifying immutable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The sets inside the map must also be unmodifiable
        Set<Integer> setForA = immutableClone.get("a");
        try {
            setForA.add(99);
            fail("Expected UnsupportedOperationException when modifying immutable set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that the immutable clone still reflects the state of the original at clone time
        assertEquals("Immutable clone should equal original at clone time",
                original, immutableClone);
    }
}
