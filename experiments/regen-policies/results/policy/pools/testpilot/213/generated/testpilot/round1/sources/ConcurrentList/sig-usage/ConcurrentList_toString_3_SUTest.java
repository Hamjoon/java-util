package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ConcurrentList#toString()} implementation.
 */
public class ConcurrentList_toString_3_SUTest {

    @Test
    public void testToString() {
        // Empty list should produce "[]"
        ConcurrentList<String> list = new ConcurrentList<>();
        assertEquals("[]", list.toString());

        // Add several elements and verify the string representation
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        assertEquals("[alpha, beta, gamma]", list.toString());

        // Remove an element and verify the updated representation
        list.remove("beta");
        assertEquals("[alpha, gamma]", list.toString());

        // Add a null element and verify that it appears as "null" in the output
        list.add(null);
        assertEquals("[alpha, gamma, null]", list.toString());
    }
}
