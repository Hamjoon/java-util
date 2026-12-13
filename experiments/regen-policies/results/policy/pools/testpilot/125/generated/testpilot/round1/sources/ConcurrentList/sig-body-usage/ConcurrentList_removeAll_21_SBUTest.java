package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_removeAll_21_SBUTest {

    @Test
    public void testRemoveAll() {
        // ----- Setup -----
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        // ----- Remove a mix of present and absent elements -----
        boolean changed = list.removeAll(Arrays.asList(2, 4, 5)); // 5 is not in the list
        assertTrue("removeAll should return true when at least one element is removed", changed);
        List<Integer> expectedAfterFirstRemoval = Arrays.asList(1, 3);
        assertEquals("List contents after removing 2 and 4", expectedAfterFirstRemoval, list);

        // ----- Attempt to remove elements that are not present -----
        boolean unchanged = list.removeAll(Collections.singleton(10));
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("List should remain unchanged when removing non‑existent elements",
                     expectedAfterFirstRemoval, list);

        // ----- Remove all remaining elements -----
        boolean removedAll = list.removeAll(Arrays.asList(1, 3));
        assertTrue("removeAll should return true when the last elements are removed", removedAll);
        assertTrue("List should be empty after removing all elements", list.isEmpty());

        // ----- Null collection should throw NPE -----
        try {
            list.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
