package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_indexOf_9_STest {

    @Test
    public void testIndexOf() {
        // Create a list and populate it with several elements, including duplicates and null.
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");   // index 0
        list.add("beta");    // index 1
        list.add(null);      // index 2
        list.add("alpha");   // index 3 (duplicate)

        // Verify that indexOf returns the first occurrence for a present element.
        assertEquals("First occurrence of \"alpha\" should be at index 0", 0, list.indexOf("alpha"));
        // Verify that indexOf returns the correct index for a non‑duplicate element.
        assertEquals("Element \"beta\" should be at index 1", 1, list.indexOf("beta"));
        // Verify that indexOf can locate a null element.
        assertEquals("Null element should be at index 2", 2, list.indexOf(null));
        // Verify that a missing element yields -1.
        assertEquals("Missing element should return -1", -1, list.indexOf("gamma"));

        // Remove the first occurrence of "alpha" and check that indexOf now points to the next one.
        list.remove("alpha"); // removes element at index 0
        // List now: ["beta", null, "alpha"]
        assertEquals("After removal, remaining \"alpha\" should be at index 2", 2, list.indexOf("alpha"));
        // Ensure other indices have shifted correctly.
        assertEquals("After removal, \"beta\" should be at index 0", 0, list.indexOf("beta"));
        assertEquals("After removal, null should be at index 1", 1, list.indexOf(null));
    }
}
