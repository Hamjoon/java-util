package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_12_SUTest {

    @Test
    public void testToArray() {
        // 1. Empty list should return an empty array
        ConcurrentList<String> empty = new ConcurrentList<>();
        Object[] emptyArray = empty.toArray();
        assertNotNull(emptyArray);
        assertEquals(0, emptyArray.length);

        // 2. Populate a list and verify the array contents
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        Object[] array = list.toArray();
        assertNotNull(array);
        assertEquals(3, array.length);
        assertArrayEquals(new Object[]{"alpha", "beta", "gamma"}, array);

        // 3. Ensure the returned array is a snapshot – further modifications do not affect it
        list.add("delta");
        assertEquals(3, array.length); // original snapshot unchanged
        assertFalse(java.util.Arrays.asList(array).contains("delta"));

        // 4. Each call to toArray() must return a new array instance
        Object[] secondArray = list.toArray();
        assertNotSame(array, secondArray);
        assertArrayEquals(new Object[]{"alpha", "beta", "gamma", "delta"}, secondArray);
    }
}
