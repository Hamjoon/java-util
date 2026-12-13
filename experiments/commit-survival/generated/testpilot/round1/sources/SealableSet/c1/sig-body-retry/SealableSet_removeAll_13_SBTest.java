package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link SealableSet#removeAll(Collection)}.
 */
public class SealableSet_removeAll_13_SBTest {

    @Test
    public void testRemoveAll() {
        // ----- Normal (unsealed) behavior -----
        Set<Integer> backing = new HashSet<>(Arrays.asList(1, 2, 3, 4));
        SealableSet<Integer> set = new SealableSet<Integer>(backing);

        // remove a mix of present and absent elements
        Collection<Integer> toRemove = Arrays.asList(2, 3, 5);
        boolean changed = set.removeAll(toRemove);

        // removeAll should report that the set changed
        assertTrue("removeAll should return true when elements are removed", changed);
        // the set should now contain only the elements that were not removed
        assertThat(set, Matchers.containsInAnyOrder(1, 4));

        // calling removeAll with a collection that has no effect should return false
        boolean unchanged = set.removeAll(Arrays.asList(6, 7));
        assertFalse("removeAll should return false when nothing is removed", unchanged);
        assertThat(set, Matchers.containsInAnyOrder(1, 4));

        // ----- Sealed behavior -----
        // Create a sealed instance directly (the SealableSet API provides a constructor
        // that accepts a 'sealed' flag).  We use a fresh backing set to avoid side‑effects.
        Set<Integer> sealedBacking = new HashSet<>(Arrays.asList(1, 4));
        SealableSet<Integer> sealedSet = new SealableSet<Integer>(sealedBacking, true);

        try {
            sealedSet.removeAll(Arrays.asList(1));
            fail("Expected IllegalStateException when calling removeAll on a sealed set");
        } catch (IllegalStateException e) {
            // expected exception – verify the message mentions sealing
            assertThat(e.getMessage(), Matchers.containsString("sealed"));
        }

        // Verify that the set content is unchanged after the failed operation
        assertThat(sealedSet, Matchers.containsInAnyOrder(1, 4));
    }
}
