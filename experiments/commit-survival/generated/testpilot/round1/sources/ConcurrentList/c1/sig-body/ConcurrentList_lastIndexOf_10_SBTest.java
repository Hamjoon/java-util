package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_SBTest {

    @Test
    public void testLastIndexOf() {
        // Create a list with duplicate elements and a null entry
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");   // index 0
        list.add("b");   // index 1
        list.add("c");   // index 2
        list.add("b");   // index 3
        list.add(null);  // index 4
        list.add("b");   // index 5

        // Verify that the last occurrence of each element is reported correctly
        assertEquals("Last index of \"b\" should be 5", 5, list.lastIndexOf("b"));
        assertEquals("Last index of \"a\" should be 0", 0, list.lastIndexOf("a"));
        assertEquals("Last index of null should be 4", 4, list.lastIndexOf(null));

        // Element that does not exist should return -1
        assertEquals("Last index of non‑existent element should be -1", -1, list.lastIndexOf("z"));

        // Remove the last occurrence of "b" and verify the new last index
        list.remove(5);
        assertEquals("After removal, last index of \"b\" should be 3", 3, list.lastIndexOf("b"));
    }
}
