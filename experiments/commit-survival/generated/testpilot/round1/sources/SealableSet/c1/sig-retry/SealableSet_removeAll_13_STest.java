package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SealableSet#removeAll(Collection)}.
 */
public class SealableSet_removeAll_13_STest {

    @Test
    public void testRemoveAll() {
        // ----- Normal operation -------------------------------------------------
        SealableSet<Integer> set = new SealableSet<Integer>();
        set.addAll(Arrays.asList(1, 2, 3, 4));

        // remove a subset
        Collection<Integer> toRemove = Arrays.asList(2, 3);
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("Set should contain only the elements not removed",
                     Arrays.asList(1, 4),
                     new ArrayList<>(set));   // preserves insertion order

        // attempt to remove elements that are not present – should return false
        boolean notChanged = set.removeAll(Arrays.asList(5, 6));
        assertFalse("removeAll should report no change when nothing is removed", notChanged);
        assertEquals("Set content must stay unchanged",
                     Arrays.asList(1, 4),
                     new ArrayList<>(set));

        // ----- Sealed behavior --------------------------------------------------
        set.seal(); // make the set immutable

        try {
            set.removeAll(Arrays.asList(1));
            fail("Expected IllegalStateException when calling removeAll on a sealed set");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }
    }
}
