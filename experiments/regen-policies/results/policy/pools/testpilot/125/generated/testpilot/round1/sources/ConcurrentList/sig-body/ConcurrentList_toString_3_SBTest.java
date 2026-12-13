package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create an empty ConcurrentList and verify its string representation
        ConcurrentList<String> list = new ConcurrentList<>();
        assertEquals("[]", list.toString());

        // Add a few elements
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // The toString implementation delegates to the underlying list's toString,
        // which follows the standard java.util.List format.
        String expected = "[alpha, beta, gamma]";
        assertEquals(expected, list.toString());

        // Remove an element and verify the updated representation
        list.remove("beta");
        assertEquals("[alpha, gamma]", list.toString());

        // Clear the list and ensure the representation is back to empty
        list.clear();
        assertEquals("[]", list.toString());
    }
}
