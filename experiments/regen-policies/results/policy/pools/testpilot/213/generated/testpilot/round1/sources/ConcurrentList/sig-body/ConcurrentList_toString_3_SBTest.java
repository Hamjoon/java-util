package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toString_3_SBTest {

    @Test
    public void testToString() {
        // Test empty list representation
        ConcurrentList<String> empty = new ConcurrentList<>();
        assertEquals("[]", empty.toString());

        // Populate list and verify string representation matches java.util.List's toString()
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("[10, 20, 30]", list.toString());

        // Modify list after initial toString call to ensure it reflects current state
        list.remove(Integer.valueOf(20));
        assertEquals("[10, 30]", list.toString());

        // Add null element and verify representation includes "null"
        list.add(null);
        assertEquals("[10, 30, null]", list.toString());
    }
}
