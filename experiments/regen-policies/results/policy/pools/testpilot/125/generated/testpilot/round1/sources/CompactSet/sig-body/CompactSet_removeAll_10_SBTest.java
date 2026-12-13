package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_removeAll_10_SBTest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a CompactSet with known elements
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Act 1: remove a mix of present and absent elements
        Collection<Integer> toRemove = Arrays.asList(2, 4, 6); // 6 is not in the set
        boolean changed = set.removeAll(toRemove);

        // Assert 1: method reports a change and the set reflects the removal
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals("Set size should be reduced by the number of removed elements", 3, set.size());
        assertFalse("Element 2 should have been removed", set.contains(2));
        assertFalse("Element 4 should have been removed", set.contains(4));
        assertTrue("Remaining elements should still be present", set.containsAll(Arrays.asList(1, 3, 5)));

        // Act 2: attempt to remove elements that are not present
        Collection<Integer> noEffect = Arrays.asList(7, 8);
        boolean changedNoEffect = set.removeAll(noEffect);

        // Assert 2: method reports no change and set remains unchanged
        assertFalse("removeAll should return false when no elements are removed", changedNoEffect);
        assertEquals("Set size should remain unchanged when nothing is removed", 3, set.size());

        // Act 3: remove with an empty collection
        boolean changedEmpty = set.removeAll(Collections.emptyList());

        // Assert 3: method reports no change for empty collection
        assertFalse("removeAll should return false when given an empty collection", changedEmpty);
        assertEquals("Set size should remain unchanged after removing an empty collection", 3, set.size());
    }
}
