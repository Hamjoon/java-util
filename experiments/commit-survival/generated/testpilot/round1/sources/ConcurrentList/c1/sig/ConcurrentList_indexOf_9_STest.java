package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_indexOf_9_STest {

    @Test
    public void testIndexOf() {
        // Create a list with a mixture of values, duplicates and a null element
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add("beta");   // duplicate
        list.add(null);      // null element
        list.add("delta");

        // 1. Verify that the first occurrence is returned
        assertEquals("First occurrence of \"beta\" should be at index 1", 1, list.indexOf("beta"));

        // 2. Verify that a null element is found at its correct index
        assertEquals("Null element should be at index 4", 4, list.indexOf(null));

        // 3. Verify that a non‑existent element returns -1
        assertEquals("Element not present should return -1", -1, list.indexOf("omega"));

        // 4. Remove the first occurrence of "beta" and verify the new index
        list.remove("beta"); // removes the element at index 1
        assertEquals("After removal, the remaining \"beta\" should shift to index 2", 2, list.indexOf("beta"));

        // 5. Clear the list and ensure indexOf always returns -1
        list.clear();
        assertEquals("Empty list should return -1 for any element", -1, list.indexOf("alpha"));
        assertEquals("Empty list should return -1 for null", -1, list.indexOf(null));
    }
}
