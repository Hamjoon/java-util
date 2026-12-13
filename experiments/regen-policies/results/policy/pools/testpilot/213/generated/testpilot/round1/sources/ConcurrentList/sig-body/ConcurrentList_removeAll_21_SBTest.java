package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_removeAll_21_SBTest {

    @Test
    public void testRemoveAll() {
        // Setup a ConcurrentList with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Remove a mix of present and absent elements
        Collection<Integer> toRemove = Arrays.asList(2, 4, 6);
        boolean changed = list.removeAll(toRemove);

        // The method should report that the list changed
        assertTrue("removeAll should return true when elements are removed", changed);
        // The resulting list should contain only the elements that were not removed
        List<Integer> expectedAfterFirstRemoval = Arrays.asList(1, 3, 5);
        assertEquals("List contents after removal are incorrect", expectedAfterFirstRemoval, list);

        // Attempt to remove elements that are not present
        Collection<Integer> absent = Collections.singleton(10);
        boolean changedAgain = list.removeAll(absent);

        // The method should report no change
        assertFalse("removeAll should return false when no elements are removed", changedAgain);
        // The list should remain unchanged
        assertEquals("List should remain unchanged when removing absent elements", expectedAfterFirstRemoval, list);
    }
}
