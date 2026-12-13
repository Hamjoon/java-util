package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

public class ConcurrentList_contains_6_SBUTest {

    @Test
    public void testContains() {
        // Create a ConcurrentList and populate it with a mix of values, including null
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(null);
        list.addAll(Arrays.asList(20, 30));

        // Positive checks
        assertTrue("List should contain 10", list.contains(10));
        assertTrue("List should contain null", list.contains(null));
        assertTrue("List should contain 20", list.contains(20));
        assertTrue("List should contain 30", list.contains(30));

        // Negative checks
        assertFalse("List should not contain 40", list.contains(40));
        assertFalse("List should not contain a different object type", list.contains("10"));

        // Remove an element and verify containment updates accordingly
        list.remove(Integer.valueOf(20));
        assertFalse("List should no longer contain 20 after removal", list.contains(20));

        // Clear the list and ensure contains always returns false
        list.clear();
        assertFalse("Empty list should not contain any element", list.contains(10));
        assertFalse("Empty list should not contain null", list.contains(null));
    }
}
