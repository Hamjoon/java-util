package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_12_SBTest {

    @Test
    public void testToArray() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Convert to array and verify contents
        Object[] array = list.toArray();
        assertArrayEquals(new Object[]{10, 20, 30}, array);

        // Verify that the returned array is a copy, not a view onto the internal storage
        array[0] = 999;
        assertEquals(Integer.valueOf(10), list.get(0));

        // Verify behavior on an empty list
        ConcurrentList<String> empty = new ConcurrentList<>();
        Object[] emptyArray = empty.toArray();
        assertNotNull(emptyArray);
        assertEquals(0, emptyArray.length);
    }
}
