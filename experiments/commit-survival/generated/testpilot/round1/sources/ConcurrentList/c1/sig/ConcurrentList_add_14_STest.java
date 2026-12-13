package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_14_STest {

    @Test
    public void testAdd() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Verify the list starts empty
        assertTrue("List should be empty initially", list.isEmpty());
        assertEquals("Initial size should be 0", 0, list.size());

        // Add first element and verify the operation result
        boolean addedFirst = list.add("first");
        assertTrue("add() should return true for a successful insertion", addedFirst);
        assertEquals("Size should be 1 after adding one element", 1, list.size());
        assertEquals("Element at index 0 should be the one just added", "first", list.get(0));

        // Add second element and verify the operation result
        boolean addedSecond = list.add("second");
        assertTrue("add() should return true for a successful insertion", addedSecond);
        assertEquals("Size should be 2 after adding second element", 2, list.size());
        assertEquals("Element at index 1 should be the second element added", "second", list.get(1));

        // Verify that the list now contains both elements in order
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
    }
}
