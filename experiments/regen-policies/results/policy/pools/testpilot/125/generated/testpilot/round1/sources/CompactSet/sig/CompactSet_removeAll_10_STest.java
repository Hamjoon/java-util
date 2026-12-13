package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link CompactSet#removeAll(Collection)}.
 */
public class CompactSet_removeAll_10_STest {

    @Test
    public void testRemoveAll() {
        // Create a CompactSet with a known content
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));

        // 1) Remove a mix of present and absent elements
        Collection<Integer> toRemove = Arrays.asList(2, 3, 5);
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should return true when at least one element is removed", changed);
        assertEquals("Set should contain only the elements that were not removed", 2, set.size());
        assertThat("Remaining elements should be 1 and 4 (order not significant)",
                set, Matchers.containsInAnyOrder(1, 4));

        // 2) Attempt to remove elements that are not present
        Collection<Integer> nonePresent = Arrays.asList(6, 7);
        boolean unchanged = set.removeAll(nonePresent);
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("Set size must stay unchanged when nothing is removed", 2, set.size());

        // 3) Remove with an empty collection
        boolean emptyRemoval = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should return false when the supplied collection is empty", emptyRemoval);
        assertEquals("Set size must stay unchanged after empty removal", 2, set.size());

        // 4) Finally, remove all remaining elements
        boolean finalRemoval = set.removeAll(Arrays.asList(1, 4));
        assertTrue("removeAll should return true when the remaining elements are removed", finalRemoval);
        assertTrue("Set should be empty after removing all elements", set.isEmpty());
    }
}
