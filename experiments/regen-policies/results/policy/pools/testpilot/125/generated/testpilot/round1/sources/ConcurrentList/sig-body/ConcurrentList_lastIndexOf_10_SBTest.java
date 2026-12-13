package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_SBTest {

    @Test
    public void testLastIndexOf() {
        // Create a ConcurrentList and populate it with duplicate values and a null
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");   // index 0
        list.add("b");   // index 1
        list.add("a");   // index 2
        list.add(null);  // index 3
        list.add("c");   // index 4
        list.add("a");   // index 5

        // Verify that lastIndexOf returns the index of the *last* occurrence
        assertEquals("Last index of \"a\" should be 5", 5, list.lastIndexOf("a"));
        assertEquals("Last index of \"b\" should be 1", 1, list.lastIndexOf("b"));
        assertEquals("Last index of null should be 3", 3, list.lastIndexOf(null));
        assertEquals("Element not present should return -1", -1, list.lastIndexOf("d"));

        // Remove the element at index 5 and verify that the last index updates correctly
        list.remove(5);
        assertEquals("After removal, last index of \"a\" should be 2", 2, list.lastIndexOf("a"));

        // Clear the list and ensure lastIndexOf behaves correctly on an empty list
        list.clear();
        assertEquals("Empty list should return -1 for any element", -1, list.lastIndexOf("a"));
        assertEquals("Empty list should return -1 for null", -1, list.lastIndexOf(null));
    }
}
