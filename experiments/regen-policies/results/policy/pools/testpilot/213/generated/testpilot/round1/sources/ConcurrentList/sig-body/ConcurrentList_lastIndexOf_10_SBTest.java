package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_SBTest {

    @Test
    public void testLastIndexOf() {
        // Create a list with duplicate values and nulls
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");   // index 0
        list.add("beta");    // index 1
        list.add("alpha");   // index 2 (duplicate)
        list.add(null);      // index 3
        list.add("gamma");   // index 4
        list.add(null);      // index 5 (duplicate null)

        // Verify last index of a duplicated element
        assertEquals("Last index of \"alpha\" should be 2", 2, list.lastIndexOf("alpha"));

        // Verify last index of null
        assertEquals("Last index of null should be 5", 5, list.lastIndexOf(null));

        // Verify element that does not exist
        assertEquals("Element not present should return -1", -1, list.lastIndexOf("delta"));

        // Remove the first occurrence of "alpha" and verify the last index updates
        list.remove("alpha"); // removes element at index 0
        // List now: ["beta", "alpha", null, "gamma", null]
        assertEquals("After removal, last index of \"alpha\" should be 1", 1, list.lastIndexOf("alpha"));

        // Remove the last null and verify last index of null updates
        list.remove(null); // removes first null (now at index 2)
        // List now: ["beta", "alpha", "gamma", null]
        assertEquals("After removing first null, last index of null should be 3", 3, list.lastIndexOf(null));
    }
}
