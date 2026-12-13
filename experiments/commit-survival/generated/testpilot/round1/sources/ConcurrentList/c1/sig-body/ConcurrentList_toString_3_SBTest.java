package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toString_3_SBTest {

    @Test
    public void testToString() {
        // Empty list should produce "[]"
        ConcurrentList<String> empty = new ConcurrentList<>();
        assertEquals("[]", empty.toString());

        // Populate the list and verify the string representation matches java.util.List's toString()
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Expected format is the same as ArrayList's toString()
        assertEquals("[10, 20, 30]", list.toString());

        // Verify that subsequent modifications are reflected in the new toString output
        list.remove(Integer.valueOf(20));
        assertEquals("[10, 30]", list.toString());

        // Add a null element and ensure it appears as "null" in the string
        list.add(null);
        assertEquals("[10, 30, null]", list.toString());
    }
}
