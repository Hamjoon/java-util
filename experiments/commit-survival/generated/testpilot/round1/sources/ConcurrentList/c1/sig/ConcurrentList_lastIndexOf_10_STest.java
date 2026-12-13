package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_STest {

    @Test
    public void testLastIndexOf() {
        // Create a list with duplicate values and nulls
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("apple");   // index 0
        list.add("banana");  // index 1
        list.add("cherry");  // index 2
        list.add("banana");  // index 3
        list.add("apple");   // index 4
        list.add(null);      // index 5
        list.add("banana");  // index 6
        list.add(null);      // index 7

        // Verify that lastIndexOf returns the index of the *last* occurrence
        assertEquals(6, list.lastIndexOf("banana"));
        assertEquals(4, list.lastIndexOf("apple"));
        assertEquals(2, list.lastIndexOf("cherry"));

        // Verify handling of null values
        assertEquals(7, list.lastIndexOf(null));

        // Verify that a value not present yields -1
        assertEquals(-1, list.lastIndexOf("durian"));
    }
}
