package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_STest {

    @Test
    public void testLastIndexOf() {
        // Create a ConcurrentList and populate it with duplicate values and nulls
        ConcurrentList<Object> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(2);
        list.add(1);
        list.add(null);
        list.add(null);

        // Verify that the last index of a value that appears multiple times is the index of its final occurrence
        assertEquals("Last index of 2 should be 3", 3, list.lastIndexOf(2));
        assertEquals("Last index of 1 should be 4", 4, list.lastIndexOf(1));

        // Verify that a value not present returns -1
        assertEquals("Value not present should return -1", -1, list.lastIndexOf(99));

        // Verify that null values are handled correctly
        assertEquals("Last index of null should be the last null added (index 6)", 6, list.lastIndexOf(null));

        // Remove the last element and ensure lastIndexOf(null) updates accordingly
        list.remove(6);
        assertEquals("After removal, last index of null should be the previous null (index 5)", 5, list.lastIndexOf(null));

        // Edge case: empty list should return -1 for any search
        ConcurrentList<Object> empty = new ConcurrentList<>();
        assertEquals("Empty list should return -1 for any element", -1, empty.lastIndexOf("anything"));
    }
}
