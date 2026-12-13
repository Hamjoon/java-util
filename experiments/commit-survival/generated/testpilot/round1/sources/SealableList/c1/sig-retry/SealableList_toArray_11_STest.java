package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_toArray_11_STest {

    @Test
    public void testToArray() {
        // Create a SealableList and populate it with known values
        SealableList<String> list = new SealableList<String>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Convert to an array and verify its contents and order
        Object[] array1 = list.toArray();
        assertNotNull("toArray() should not return null", array1);
        assertEquals("Array length should match list size", 3, array1.length);
        assertEquals("first", array1[0]);
        assertEquals("second", array1[1]);
        assertEquals("third", array1[2]);

        // Modifying the returned array must not affect the original list
        array1[0] = "modified";
        assertEquals("Modification of the array must not change the list",
                     "first", list.get(0));

        // A second call to toArray() must return a new array instance
        Object[] array2 = list.toArray();
        assertNotSame("Each call to toArray() should return a new array instance", array1, array2);
        assertArrayEquals("The new array must contain the same elements in the same order",
                          new Object[]{"first", "second", "third"}, array2);
    }
}
