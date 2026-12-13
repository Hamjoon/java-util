package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toString_3_STest {

    @Test
    public void testToString() {
        // Create an empty ConcurrentList and verify its string representation
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("[]", list.toString());

        // Populate the list
        list.add(1);
        list.add(2);
        list.add(3);
        String snapshot = list.toString();

        // Verify the expected format
        assertEquals("[1, 2, 3]", snapshot);

        // Ensure that toString returns a snapshot, not a live view
        list.add(4);
        assertEquals("[1, 2, 3]", snapshot);          // original snapshot unchanged
        assertEquals("[1, 2, 3, 4]", list.toString()); // current state reflects new element
    }
}
