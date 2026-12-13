package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_STest {

    @Test
    public void testLastIndexOf() {
        // Empty list should return -1 for any element
        ConcurrentList<Integer> empty = new ConcurrentList<>();
        assertEquals(-1, empty.lastIndexOf(42));

        // Populate a list with duplicates and nulls
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");   // index 0
        list.add("beta");    // index 1
        list.add("alpha");   // index 2 (duplicate)
        list.add(null);      // index 3
        list.add("gamma");   // index 4
        list.add(null);      // index 5 (second null)

        // Verify lastIndexOf for existing non‑null elements
        assertEquals(2, list.lastIndexOf("alpha")); // last occurrence at index 2
        assertEquals(1, list.lastIndexOf("beta"));  // only occurrence at index 1
        assertEquals(4, list.lastIndexOf("gamma")); // only occurrence at index 4

        // Verify lastIndexOf for a value that is not present
        assertEquals(-1, list.lastIndexOf("delta"));

        // Verify lastIndexOf for null values
        assertEquals(5, list.lastIndexOf(null)); // last null at index 5
    }
}
