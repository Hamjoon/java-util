package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#removeAll(java.util.Collection)}.
 */
public class ConcurrentSet_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a set with three distinct elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Act 1: remove a mix of present and absent elements
        List<Integer> toRemove = Arrays.asList(2, 4);
        boolean changed = set.removeAll(toRemove);

        // Assert 1: method reports a change and only the existing element (2) is removed
        assertTrue("removeAll should return true when at least one element is removed", changed);
        assertThat("Set should contain only the remaining elements", set,
                Matchers.containsInAnyOrder(1, 3));

        // Act 2: attempt to remove elements that are not present
        List<Integer> nonExisting = Arrays.asList(5, 6);
        boolean unchanged = set.removeAll(nonExisting);

        // Assert 2: method reports no change and the set stays the same
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertThat("Set should remain unchanged after removing non‑existent elements", set,
                Matchers.containsInAnyOrder(1, 3));
    }
}
