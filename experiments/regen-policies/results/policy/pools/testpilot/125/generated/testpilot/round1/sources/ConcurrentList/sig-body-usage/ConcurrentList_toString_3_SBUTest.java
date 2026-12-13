package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toString_3_SBUTest {

    @Test
    public void testToString() {
        // Empty list should produce "[]"
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("[]", list.toString());

        // Add a few elements and verify the string representation matches the underlying List's toString()
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("[10, 20, 30]", list.toString());

        // Capture the current string, then mutate the list and ensure the captured string remains unchanged
        String snapshot = list.toString();
        list.add(40);
        assertEquals("[10, 20, 30]", snapshot);

        // Final state should reflect the new element
        assertEquals("[10, 20, 30, 40]", list.toString());
    }
}
