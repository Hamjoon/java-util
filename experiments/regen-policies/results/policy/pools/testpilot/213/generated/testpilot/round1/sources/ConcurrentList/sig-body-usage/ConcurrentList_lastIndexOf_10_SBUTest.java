package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_SBUTest {

    @Test
    public void testLastIndexOf() {
        // Create a ConcurrentList and populate it with duplicate values and a null.
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");   // index 0
        list.add("b");   // index 1
        list.add("c");   // index 2
        list.add("b");   // index 3
        list.add(null);  // index 4
        list.add("b");   // index 5

        // Verify that the last occurrence of "b" is the element at index 5.
        assertEquals("Last index of \"b\" should be 5", 5, list.lastIndexOf("b"));

        // Verify that the last occurrence of "a" (only one occurrence) is at index 0.
        assertEquals("Last index of \"a\" should be 0", 0, list.lastIndexOf("a"));

        // Verify that the last occurrence of null is at index 4.
        assertEquals("Last index of null should be 4", 4, list.lastIndexOf(null));

        // Verify that a value not present returns -1.
        assertEquals("Last index of non‑existent element should be -1", -1, list.lastIndexOf("z"));

        // Verify that an equal but distinct object is found at the same index.
        String equalC = new String("c");
        assertEquals("Last index of a distinct but equal \"c\" should be 2", 2, list.lastIndexOf(equalC));

        // Remove the last "b" and ensure the new last index is updated correctly.
        list.remove(5); // removes the element at index 5 (the last "b")
        assertEquals("After removal, last index of \"b\" should be 3", 3, list.lastIndexOf("b"));
    }
}
