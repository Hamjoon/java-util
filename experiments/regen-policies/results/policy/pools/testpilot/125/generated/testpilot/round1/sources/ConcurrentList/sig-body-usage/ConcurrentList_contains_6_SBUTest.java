package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_contains_6_SBUTest {

    @Test
    public void testContains() {
        // Create a new ConcurrentList and populate it with a mix of values, including null.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(null);
        list.add(2);

        // Verify that the list reports containment correctly for existing elements.
        assertTrue("List should contain 1", list.contains(1));
        assertTrue("List should contain null", list.contains(null));
        assertTrue("List should contain 2", list.contains(2));

        // Verify that the list reports false for an element that was never added.
        assertFalse("List should not contain 3", list.contains(3));

        // Remove an element and verify that containment is updated.
        // remove(int index) removes the element at the given position.
        list.remove(0); // removes the element '1' that was at index 0
        assertFalse("List should no longer contain 1 after removal", list.contains(1));

        // Ensure that null and the remaining element are still reported correctly.
        assertTrue("List should still contain null", list.contains(null));
        assertTrue("List should still contain 2", list.contains(2));
    }
}
