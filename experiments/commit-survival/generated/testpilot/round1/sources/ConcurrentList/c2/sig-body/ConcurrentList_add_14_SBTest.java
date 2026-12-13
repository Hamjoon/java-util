package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_14_SBTest {

    @Test
    public void testAdd() {
        // Create an empty ConcurrentList
        ConcurrentList<Integer> list = new ConcurrentList<>();

        // Add first element and verify the operation result
        boolean addedFirst = list.add(42);
        assertTrue("add should return true for a successful insertion", addedFirst);
        assertEquals("size should be 1 after adding one element", 1, list.size());
        assertEquals("element at index 0 should be the one that was added", Integer.valueOf(42), list.get(0));

        // Add second element and verify the operation result
        boolean addedSecond = list.add(7);
        assertTrue("add should return true for a successful insertion", addedSecond);
        assertEquals("size should be 2 after adding a second element", 2, list.size());
        assertEquals("element at index 1 should be the second element added", Integer.valueOf(7), list.get(1));
    }
}
