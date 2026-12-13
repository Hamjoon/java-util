package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class MapUtilities_cloneMapOfSets_5_SBTest {

    @Test
    public void testCloneMapOfSets() {
        // ----- arrange -----
        Map<String, Set<Integer>> original = new HashMap<>();
        Set<Integer> setA = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> setB = new HashSet<>(Arrays.asList(4, 5));
        original.put("A", setA);
        original.put("B", setB);

        // ----- act (mutable clone) -----
        Map<String, Set<Integer>> mutableClone = MapUtilities.cloneMapOfSets(original, false);

        // ----- assert (mutable clone) -----
        // different map instance
        assertNotSame("Clone should be a different map instance", original, mutableClone);
        // same keys
        assertEquals("Clone should contain same keys", original.keySet(), mutableClone.keySet());
        // each set is a different instance but equal content
        for (String key : original.keySet()) {
            Set<Integer> origSet = original.get(key);
            Set<Integer> cloneSet = mutableClone.get(key);
            assertNotSame("Set for key '" + key + "' should be a different instance", origSet, cloneSet);
            assertEquals("Set content for key '" + key + "' should be equal", origSet, cloneSet);
        }

        // modifications to original should not affect clone
        original.get("A").add(99);
        assertFalse("Clone's set should not reflect changes to original", mutableClone.get("A").contains(99));

        // modifications to clone should not affect original
        mutableClone.get("B").remove(4);
        assertTrue("Original's set should not reflect changes to clone", original.get("B").contains(4));

        // ----- act (immutable clone) -----
        Map<String, Set<Integer>> immutableClone = MapUtilities.cloneMapOfSets(original, true);

        // ----- assert (immutable clone) -----
        // map should be unmodifiable
        try {
            immutableClone.put("C", new HashSet<>());
            fail("Immutable map should throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException ignored) {}

        // each set should be unmodifiable
        for (String key : immutableClone.keySet()) {
            Set<Integer> set = immutableClone.get(key);
            try {
                set.add(123);
                fail("Set for key '" + key + "' should be unmodifiable");
            } catch (UnsupportedOperationException ignored) {}
        }

        // content should still match original at the time of cloning
        assertThat(immutableClone.keySet(), containsInAnyOrder("A", "B"));
        assertThat(immutableClone.get("A"), containsInAnyOrder(1, 2, 3, 99)); // 99 was added earlier to original
        assertThat(immutableClone.get("B"), containsInAnyOrder(4, 5));
    }
}
