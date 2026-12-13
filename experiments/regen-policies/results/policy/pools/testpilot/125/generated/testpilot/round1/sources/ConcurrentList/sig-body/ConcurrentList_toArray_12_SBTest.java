package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_12_SBTest {

    @Test
    public void testToArray() {
        // Populate a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Convert to array and verify size and order
        Object[] array = list.toArray();
        assertEquals("Array length should match list size", 3, array.length);
        assertArrayEquals("Array contents should reflect list order",
                new Object[]{"alpha", "beta", "gamma"}, array);

        // Changing the returned array must not affect the original list
        array[0] = "delta";
        assertEquals("Original list element should remain unchanged after array mutation",
                "alpha", list.get(0));

        // Verify behavior on an empty ConcurrentList
        ConcurrentList<Integer> empty = new ConcurrentList<>();
        Object[] emptyArray = empty.toArray();
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);
        assertArrayEquals("Empty array should be equal to a new zero‑length array",
                new Object[0], emptyArray);
    }
}
