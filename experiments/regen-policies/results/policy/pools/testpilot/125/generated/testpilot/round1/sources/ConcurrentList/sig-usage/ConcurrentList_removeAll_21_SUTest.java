package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_removeAll_21_SUTest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a list with duplicate and distinct elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 2, 4));

        // Act 1: remove a collection that contains some present elements (2) and some absent (5)
        boolean changed = list.removeAll(Arrays.asList(2, 5));

        // Assert 1: the method should report a change
        assertTrue("removeAll should return true when the list is modified", changed);
        // The list should no longer contain any 2s and retain original order of remaining items
        List<Integer> expectedAfterFirstRemoval = Arrays.asList(1, 3, 4);
        assertEquals("List content after removing 2s", expectedAfterFirstRemoval, list);

        // Act 2: attempt to remove a collection that has no matching elements
        boolean unchanged = list.removeAll(Collections.singleton(99));

        // Assert 2: the method should report no change and the list should stay the same
        assertFalse("removeAll should return false when nothing is removed", unchanged);
        assertEquals("List should remain unchanged when removing non‑existent elements",
                     expectedAfterFirstRemoval, list);

        // Act 3: remove an empty collection
        boolean emptyRemoval = list.removeAll(Collections.emptyList());

        // Assert 3: removing an empty collection must not modify the list
        assertFalse("removeAll should return false when given an empty collection", emptyRemoval);
        assertEquals("List should remain unchanged after removing an empty collection",
                     expectedAfterFirstRemoval, list);
    }
}
