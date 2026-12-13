package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_12_STest {

    @Test
    public void testToArray() {
        // Prepare a list with several elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Convert to array and verify size and order
        Object[] array = list.toArray();
        assertEquals("Array length should match list size", 3, array.length);
        assertEquals("First element should be 'alpha'", "alpha", array[0]);
        assertEquals("Second element should be 'beta'", "beta", array[1]);
        assertEquals("Third element should be 'gamma'", "gamma", array[2]);

        // Keep a copy of the original array for later comparison
        Object[] originalArray = array.clone();

        // Ensure the returned array is a copy – mutating it must not affect the list
        array[0] = "delta";
        assertEquals("List element should remain unchanged after array mutation", "alpha", list.get(0));

        // A second call must return a new array instance with the same contents as the original list
        Object[] secondArray = list.toArray();
        assertNotSame("Each call to toArray should return a new array instance", array, secondArray);
        assertArrayEquals("Both arrays should contain identical elements", originalArray, secondArray);

        // Verify behaviour on an empty list
        ConcurrentList<Integer> emptyList = new ConcurrentList<>();
        Object[] emptyArray = emptyList.toArray();
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);
    }
}
