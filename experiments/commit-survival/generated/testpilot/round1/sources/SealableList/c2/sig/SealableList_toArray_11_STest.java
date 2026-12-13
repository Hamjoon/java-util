package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_toArray_11_STest {

    @Test
    public void testToArray() {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // First call to toArray()
        Object[] firstArray = list.toArray();

        // Verify size and content
        assertEquals("Array length should match list size", 3, firstArray.length);
        assertEquals("First element should be 'alpha'", "alpha", firstArray[0]);
        assertEquals("Second element should be 'beta'", "beta", firstArray[1]);
        assertEquals("Third element should be 'gamma'", "gamma", firstArray[2]);

        // Ensure that a second call returns a new array instance with the same content
        Object[] secondArray = list.toArray();
        assertNotSame("Each call to toArray() should return a new array instance", firstArray, secondArray);
        assertArrayEquals("Both arrays should contain the same elements in the same order", firstArray, secondArray);

        // Modify the original list after obtaining the array
        list.add("delta");

        // The previously obtained array must remain unchanged
        assertEquals("Original array length must remain unchanged after list modification", 3, firstArray.length);
        assertEquals("Original array should still contain 'alpha' as first element", "alpha", firstArray[0]);
        assertEquals("Original array should still contain 'beta' as second element", "beta", firstArray[1]);
        assertEquals("Original array should still contain 'gamma' as third element", "gamma", firstArray[2]);

        // A new call to toArray() should reflect the updated list
        Object[] updatedArray = list.toArray();
        assertEquals("Updated array length should reflect new list size", 4, updatedArray.length);
        assertEquals("New element should be 'delta' at the end of the array", "delta", updatedArray[3]);
    }
}
