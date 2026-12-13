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
        // ----- set‑up original map of sets -----
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Arrays.asList(1, 2)));
        original.put("b", new HashSet<>(Collections.singletonList(3)));

        // ----- mutable clone (immutable = false) -----
        Map<String, Set<Integer>> mutableClone = MapUtilities.cloneMapOfSets(original, false);

        // distinct map instances
        assertNotSame("Mutable clone should be a different map instance", original, mutableClone);
        // same keys and values (by equality)
        assertEquals(original, mutableClone);
        // each value set must be a new instance
        assertNotSame(original.get("a"), mutableClone.get("a"));
        assertNotSame(original.get("b"), mutableClone.get("b"));

        // changes to original must NOT affect mutable clone
        original.get("a").add(99);
        assertFalse("Mutable clone must not reflect changes to original set", mutableClone.get("a").contains(99));

        // changes to mutable clone must NOT affect original
        mutableClone.get("b").add(100);
        assertFalse("Original must not reflect changes to mutable clone", original.get("b").contains(100));

        // ----- immutable clone (immutable = true) -----
        Map<String, Set<Integer>> immutableClone = MapUtilities.cloneMapOfSets(original, true);

        // distinct map instance
        assertNotSame("Immutable clone should be a different map instance", original, immutableClone);
        // same content by equality
        assertEquals(original, immutableClone);

        // map should be unmodifiable
        try {
            immutableClone.put("c", new HashSet<>());
            fail("Immutable map should throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each set should be unmodifiable
        Set<Integer> setA = immutableClone.get("a");
        try {
            setA.add(5);
            fail("Immutable set should throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // because the implementation wraps the original sets, modifications to the original
        // are reflected in the immutable view
        original.get("a").add(200);
        assertTrue("Immutable view should reflect changes made to the underlying original set",
                immutableClone.get("a").contains(200));
    }
}
