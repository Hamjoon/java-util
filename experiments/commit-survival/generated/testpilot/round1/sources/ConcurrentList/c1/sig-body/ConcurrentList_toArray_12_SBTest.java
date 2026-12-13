package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_12_SBTest {

    @Test
    public void testToArray() {
        // Create an empty ConcurrentList and verify toArray returns an empty array
        ConcurrentList<Integer> list = new ConcurrentList<>();
        Object[] empty = list.toArray();
        assertEquals("Empty list should produce empty array", 0, empty.length);

        // Populate the list
        list.add(10);
        list.add(20);
        list.add(30);

        // Snapshot the current contents
        Object[] snapshot = list.toArray();
        assertArrayEquals("Snapshot should contain the three added elements in order",
                new Object[]{10, 20, 30}, snapshot);

        // Modify the list after taking the snapshot
        list.add(40);

        // The previously captured array must remain unchanged
        assertArrayEquals("Snapshot must remain unchanged after list mutation",
                new Object[]{10, 20, 30}, snapshot);

        // A new call to toArray should reflect the current state of the list
        Object[] updated = list.toArray();
        assertArrayEquals("Updated array should reflect the added element",
                new Object[]{10, 20, 30, 40}, updated);
    }
}
