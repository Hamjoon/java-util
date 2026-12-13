package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_cloneMapOfSets_5_STest {

    @Test
    public void testCloneMapOfSets() {
        // ----- set up original map -----
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Arrays.asList(1, 2, 3)));
        original.put("b", new HashSet<>(Arrays.asList(4, 5)));
        original.put("c", new HashSet<>()); // empty set

        // ----- immutable clone -----
        Map<String, Set<Integer>> immutableClone = MapUtilities.cloneMapOfSets(original, true);

        // verify deep copy (different map and set instances)
        assertNotSame("Clone map should be a different instance", original, immutableClone);
        assertEquals("Clone should contain same keys", original.keySet(), immutableClone.keySet());
        for (String key : original.keySet()) {
            Set<Integer> origSet = original.get(key);
            Set<Integer> cloneSet = immutableClone.get(key);
            assertNotSame("Set for key '" + key + "' should be a different instance", origSet, cloneSet);
            assertEquals("Set contents for key '" + key + "' should be equal", origSet, cloneSet);
        }

        // verify immutability of the map
        try {
            immutableClone.put("d", new HashSet<>(Collections.singleton(6)));
            fail("Expected UnsupportedOperationException when modifying immutable clone map");
        } catch (UnsupportedOperationException ignored) { }

        // verify immutability of the inner sets
        try {
            immutableClone.get("a").add(99);
            fail("Expected UnsupportedOperationException when modifying immutable clone set");
        } catch (UnsupportedOperationException ignored) { }

        // ----- mutable clone -----
        Map<String, Set<Integer>> mutableClone = MapUtilities.cloneMapOfSets(original, false);

        // verify deep copy again
        assertNotSame("Mutable clone map should be a different instance", original, mutableClone);
        for (String key : original.keySet()) {
            Set<Integer> origSet = original.get(key);
            Set<Integer> cloneSet = mutableClone.get(key);
            assertNotSame("Mutable clone set for key '" + key + "' should be a different instance", origSet, cloneSet);
            assertEquals("Mutable clone set contents for key '" + key + "' should be equal", origSet, cloneSet);
        }

        // modify mutable clone and ensure original is unchanged
        mutableClone.put("d", new HashSet<>(Collections.singleton(6)));
        assertTrue("Mutable clone should contain new key 'd'", mutableClone.containsKey("d"));
        assertFalse("Original map should not contain new key 'd'", original.containsKey("d"));

        mutableClone.get("a").add(99);
        assertTrue("Mutable clone set for 'a' should contain added element", mutableClone.get("a").contains(99));
        assertFalse("Original set for 'a' should not contain added element", original.get("a").contains(99));
    }
}
