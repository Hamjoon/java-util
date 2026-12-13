package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_indexOf_9_SBTest {

    @Test
    public void testIndexOf() {
        // Create an empty ConcurrentList and verify indexOf returns -1 for any element
        ConcurrentList<String> list = new ConcurrentList<>();
        assertEquals("Empty list should return -1 for any element", -1, list.indexOf("a"));
        assertEquals("Empty list should return -1 for null", -1, list.indexOf(null));

        // Populate the list with duplicate and distinct values
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("b"); // duplicate "b"

        // Verify indexOf returns the first occurrence index
        assertEquals("First element 'a' should be at index 0", 0, list.indexOf("a"));
        assertEquals("First occurrence of 'b' should be at index 1", 1, list.indexOf("b"));
        assertEquals("Element 'c' should be at index 2", 2, list.indexOf("c"));
        assertEquals("Non‑existent element should return -1", -1, list.indexOf("d"));

        // Verify that null values are handled correctly
        list.add(null);
        // The null element is added at index 4 (0‑based indexing)
        assertEquals("Null element should be found at the last index", 4, list.indexOf(null));

        // Remove the first occurrence of "b" and ensure index updates correctly
        list.remove("b"); // removes the element at index 1
        assertEquals("After removal, the remaining 'b' should shift to index 2", 2, list.indexOf("b"));
        assertEquals("Index of 'c' should now be 1 after removal", 1, list.indexOf("c"));
    }
}
