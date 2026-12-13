package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_SUTest {

    @Test
    public void testLastIndexOf() {
        // Create a ConcurrentList and populate it with a mixture of values,
        // including duplicates and a null element.
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");   // index 0
        list.add("beta");    // index 1
        list.add("gamma");   // index 2
        list.add("beta");    // index 3
        list.add(null);      // index 4
        list.add("beta");    // index 5

        // Verify that the last occurrence of a duplicated element is reported correctly.
        assertEquals("Last index of \"beta\" should be 5", 5, list.lastIndexOf("beta"));

        // Verify that the first (and only) occurrence of a unique element is reported correctly.
        assertEquals("Last index of \"alpha\" should be 0", 0, list.lastIndexOf("alpha"));

        // Verify that a null element is handled correctly.
        assertEquals("Last index of null should be 4", 4, list.lastIndexOf(null));

        // Verify that an element not present in the list returns -1.
        assertEquals("Last index of a non‑existent element should be -1", -1, list.lastIndexOf("delta"));

        // Remove the last occurrence of "beta" and check that the new last index updates.
        list.remove(5);
        assertEquals("After removal, last index of \"beta\" should be 3", 3, list.lastIndexOf("beta"));

        // Add another "beta" at the end and verify the index again.
        list.add("beta"); // new index 5
        assertEquals("After re‑adding, last index of \"beta\" should be 5", 5, list.lastIndexOf("beta"));
    }
}
