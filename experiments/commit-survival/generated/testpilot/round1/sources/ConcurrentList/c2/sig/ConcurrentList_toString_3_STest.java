package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toString_3_STest {

    @Test
    public void testToString() {
        // Create a ConcurrentList and populate it with a few elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Capture the string representation
        String firstSnapshot = list.toString();

        // Verify that the representation matches the standard List format
        assertEquals("[1, 2, 3]", firstSnapshot);

        // Modify the list after the snapshot was taken
        list.add(4);

        // The previously captured string must remain unchanged
        assertEquals("[1, 2, 3]", firstSnapshot);

        // A fresh call to toString should reflect the updated contents
        assertEquals("[1, 2, 3, 4]", list.toString());
    }
}
