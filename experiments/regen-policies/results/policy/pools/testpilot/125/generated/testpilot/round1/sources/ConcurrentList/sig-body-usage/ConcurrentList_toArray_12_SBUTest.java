package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_12_SBUTest {

    @Test
    public void testToArray() {
        // Prepare a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Convert to array
        Object[] array = list.toArray();

        // Verify size and content order
        assertEquals("Array length should match list size", 3, array.length);
        assertArrayEquals("Array content should reflect list order",
                new Object[]{"alpha", "beta", "gamma"}, array);

        // Ensure the returned array is a snapshot – further modifications to the list
        // must not affect the previously obtained array.
        list.add("delta");
        assertEquals("Array length should remain unchanged after list mutation", 3, array.length);
        assertArrayEquals("Array content should remain unchanged after list mutation",
                new Object[]{"alpha", "beta", "gamma"}, array);

        // Test with an empty ConcurrentList
        ConcurrentList<Integer> emptyList = new ConcurrentList<>();
        Object[] emptyArray = emptyList.toArray();
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);
    }
}
