package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConcurrentList_toString_3_SBUTest {

    @Test
    public void testToString() {
        // Test empty list representation
        ConcurrentList<Integer> emptyList = new ConcurrentList<>();
        assertEquals("[]", emptyList.toString());

        // Populate list and verify standard List toString format
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        assertEquals("[1, 2, 3]", list.toString());

        // Verify that toString reflects current state after further modifications
        list.add(4);
        assertEquals("[1, 2, 3, 4]", list.toString());

        // Remove an element and check representation again
        list.remove(Integer.valueOf(2));
        assertEquals("[1, 3, 4]", list.toString());
    }
}
