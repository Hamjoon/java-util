package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_12_STest {

    @Test
    public void testToArray() {
        // Create a list and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Convert to array and verify contents and order
        Object[] firstArray = list.toArray();
        assertEquals("Array length should match list size", 3, firstArray.length);
        assertEquals("First element should be 'alpha'", "alpha", firstArray[0]);
        assertEquals("Second element should be 'beta'", "beta", firstArray[1]);
        assertEquals("Third element should be 'gamma'", "gamma", firstArray[2]);

        // Modifying the returned array must not affect the original list
        firstArray[0] = "delta";
        assertEquals("List element should remain unchanged after array mutation", "alpha", list.get(0));

        // Subsequent calls must return a new array instance
        Object[] secondArray = list.toArray();
        assertNotSame("Each call to toArray should return a new array instance", firstArray, secondArray);

        // The new array must still reflect the current list contents (unchanged)
        Object[] expected = new Object[]{"alpha", "beta", "gamma"};
        assertArrayEquals("Second array should contain the same elements as the list", expected, secondArray);

        // Verify behavior on an empty list
        ConcurrentList<Integer> emptyList = new ConcurrentList<>();
        Object[] emptyArray = emptyList.toArray();
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);
    }
}
