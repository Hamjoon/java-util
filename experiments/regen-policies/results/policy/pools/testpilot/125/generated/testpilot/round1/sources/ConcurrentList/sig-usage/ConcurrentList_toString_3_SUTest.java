package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toString_3_SUTest {

    @Test
    public void testToString() {
        // Create an empty ConcurrentList and verify its string representation
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("[]", list.toString());

        // Add several elements and verify the format matches a normal List toString()
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("[10, 20, 30]", list.toString());

        // Remove an element and verify the updated representation
        list.remove(Integer.valueOf(20));
        assertEquals("[10, 30]", list.toString());

        // Add a null element and verify that it appears as "null" in the output
        list.add(null);
        assertEquals("[10, 30, null]", list.toString());
    }
}
