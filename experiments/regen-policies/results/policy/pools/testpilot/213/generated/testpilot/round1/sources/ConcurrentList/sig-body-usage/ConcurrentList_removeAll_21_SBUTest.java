package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class ConcurrentList_removeAll_21_SBUTest {

    @Test
    public void testRemoveAll() {
        // Setup a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        // Remove a mix of present and absent elements
        boolean changed = list.removeAll(Arrays.asList(2, 4, 5));
        // The operation should report a change because 2 and 4 were present
        assertTrue("removeAll should return true when elements are removed", changed);
        // The list should now contain only the elements that were not removed, preserving order
        List<Integer> expectedAfterFirstRemoval = Arrays.asList(1, 3);
        assertEquals("List contents after first removeAll are incorrect", expectedAfterFirstRemoval, list);

        // Attempt to remove elements that are not in the list
        boolean unchanged = list.removeAll(Collections.singleton(99));
        // No elements were removed, so the method should return false
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        // The list should remain unchanged
        assertEquals("List should remain unchanged when removeAll removes nothing", expectedAfterFirstRemoval, list);
    }
}
