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

        // Populate list and verify string representation matches java.util.List format
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("[10, 20, 30]", list.toString());

        // Ensure that modifications after toString do not affect the previously captured string
        String snapshot = list.toString();
        list.add(40);
        assertEquals("[10, 20, 30, 40]", list.toString());
        assertEquals("[10, 20, 30]", snapshot);
    }
}
