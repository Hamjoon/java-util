package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_cloneMapOfSets_5_SBTest {

    @Test
    public void testCloneMapOfSets() {
        // ----- arrange -----
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Arrays.asList(1, 2)));
        original.put("b", new HashSet<>(Collections.singletonList(3)));
        original.put("c", new HashSet<>()); // empty set

        // ----- act (mutable clone) -----
        Map<String, Set<Integer>> mutableClone = MapUtilities.cloneMapOfSets(original, false);

        // ----- assert (structure & independence) -----
        assertEquals("Clone should have same size as original", original.size(), mutableClone.size());
        for (String key : original.keySet()) {
            assertTrue("Clone must contain key: " + key, mutableClone.containsKey(key));
            Set<Integer> origSet = original.get(key);
            Set<Integer> cloneSet = mutableClone.get(key);
            assertEquals("Set contents must be equal for key " + key, origSet, cloneSet);
            assertNotSame("Set instances must be different for key " + key, origSet, cloneSet);
        }

        // modify original and ensure clone is unaffected
        original.get("a").add(99);
        assertFalse("Clone's set must not reflect changes to original", mutableClone.get("a").contains(99));

        // modify clone and ensure original is unaffected
        mutableClone.get("b").remove(3);
        assertTrue("Original's set must not reflect changes to clone", original.get("b").contains(3));

        // ----- act (immutable clone) -----
        Map<String, Set<Integer>> immutableClone = MapUtilities.cloneMapOfSets(original, true);

        // ----- assert (immutability) -----
        // map should be unmodifiable
        try {
            immutableClone.put("newKey", new HashSet<>(Arrays.asList(5)));
            fail("Expected UnsupportedOperationException when modifying immutable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each set should be unmodifiable
        for (Map.Entry<String, Set<Integer>> entry : immutableClone.entrySet()) {
            try {
                entry.getValue().add(123);
                fail("Expected UnsupportedOperationException when modifying immutable set for key " + entry.getKey());
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // content must still match original at the time of cloning
        for (String key : original.keySet()) {
            assertTrue("Immutable clone must contain key: " + key, immutableClone.containsKey(key));
            assertEquals("Immutable clone set contents must match original for key " + key,
                    original.get(key), immutableClone.get(key));
        }
    }
}
