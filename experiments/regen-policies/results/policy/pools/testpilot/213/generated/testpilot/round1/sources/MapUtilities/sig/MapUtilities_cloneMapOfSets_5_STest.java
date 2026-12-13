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
        // ----- set up original mutable map of sets -----
        Map<String, Set<Integer>> original = new HashMap<>();
        Set<Integer> setA = new HashSet<>(Arrays.asList(1, 2));
        Set<Integer> setB = new HashSet<>(Collections.singletonList(3));
        original.put("a", setA);
        original.put("b", setB);

        // ----- clone with immutable = false -----
        Map<String, Set<Integer>> cloneMutable = MapUtilities.cloneMapOfSets(original, false);

        // verify a new map instance is returned
        assertNotSame("Clone should be a different map instance", original, cloneMutable);
        // same size and same keys
        assertEquals(original.size(), cloneMutable.size());
        assertThat(cloneMutable.keySet(), Matchers.containsInAnyOrder("a", "b"));

        // each set should be a new instance but contain the same elements
        for (String key : original.keySet()) {
            Set<Integer> origSet = original.get(key);
            Set<Integer> clonedSet = cloneMutable.get(key);
            assertNotSame("Set for key '" + key + "' should be a different instance", origSet, clonedSet);
            assertEquals("Set contents should be equal for key '" + key + "'", origSet, clonedSet);
        }

        // mutating the original should not affect the clone
        original.get("a").add(99);
        assertFalse("Clone's set should not contain the newly added element",
                cloneMutable.get("a").contains(99));

        // ----- clone with immutable = true -----
        Map<String, Set<Integer>> cloneImmutable = MapUtilities.cloneMapOfSets(original, true);

        // the returned map must be unmodifiable
        try {
            cloneImmutable.put("c", new HashSet<>());
            fail("Expected UnsupportedOperationException when modifying immutable clone map");
        } catch (UnsupportedOperationException ignored) { }

        // each inner set must also be unmodifiable
        for (Set<Integer> innerSet : cloneImmutable.values()) {
            try {
                innerSet.add(123);
                fail("Expected UnsupportedOperationException when modifying immutable inner set");
            } catch (UnsupportedOperationException ignored) { }
        }

        // verify that the immutable clone still reflects the state of the original at clone time
        // (i.e., it should contain the element 99 we added earlier to the original's "a" set)
        assertTrue("Immutable clone should contain element added to original before cloning",
                cloneImmutable.get("a").contains(99));
    }
}
