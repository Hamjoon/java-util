package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link CompactSet#removeAll(java.util.Collection)}.
 */
public class CompactSet_removeAll_11_STest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a set with known elements
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(4);

        // Act 1: remove a mix of present and absent elements
        List<Integer> toRemove = Arrays.asList(2, 3, 5);
        boolean changed = set.removeAll(toRemove);

        // Assert 1: method reports a change and the set reflects the removal
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals("Set should contain exactly two elements after removal", 2, set.size());
        assertTrue("Set should still contain element 1", set.contains(1));
        assertTrue("Set should still contain element 4", set.contains(4));
        assertFalse("Element 2 should have been removed", set.contains(2));
        assertFalse("Element 3 should have been removed", set.contains(3));

        // Act 2: attempt to remove elements that are not present
        List<Integer> absent = Arrays.asList(6, 7);
        boolean changedAbsent = set.removeAll(absent);

        // Assert 2: method reports no change and the set remains unchanged
        assertFalse("removeAll should return false when no elements are removed", changedAbsent);
        assertEquals("Set size should remain unchanged when removing absent elements", 2, set.size());

        // Act 3: remove the remaining elements
        boolean changedAll = set.removeAll(Arrays.asList(1, 4));

        // Assert 3: set becomes empty
        assertTrue("removeAll should return true when remaining elements are removed", changedAll);
        assertTrue("Set should be empty after removing all elements", set.isEmpty());
    }
}
