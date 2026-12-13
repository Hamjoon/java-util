package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SealableSet#removeAll(Collection)}.
 */
public class SealableSet_removeAll_13_STest {

    @Test
    public void testRemoveAll() {
        // Create a mutable SealableSet with known elements.
        SealableSet<Integer> set = new SealableSet<>(Arrays.asList(1, 2, 3, 4));

        // Remove a collection that partially overlaps the set.
        Collection<Integer> toRemove = Arrays.asList(2, 5);
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertThat("Set should contain the remaining elements", set,
                Matchers.containsInAnyOrder(1, 3, 4));

        // Attempt to remove a collection that does not affect the set.
        boolean unchanged = set.removeAll(Collections.singleton(10));
        assertFalse("removeAll should report no change when nothing is removed", unchanged);
        assertThat("Set should remain unchanged", set,
                Matchers.containsInAnyOrder(1, 3, 4));

        // Seal the set and verify that further modifications are prohibited.
        set.seal();
        try {
            set.removeAll(Collections.singleton(1));
            fail("Expected IllegalStateException when calling removeAll on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
