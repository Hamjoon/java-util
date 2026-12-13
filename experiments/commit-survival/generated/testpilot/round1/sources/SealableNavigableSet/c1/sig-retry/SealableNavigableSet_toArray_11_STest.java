package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableSet_toArray_11_STest {

    @Test
    public void testToArray() {
        // Create a SealableNavigableSet and add elements in unsorted order
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        set.add(3);
        set.add(1);
        set.add(2);

        // Convert to an array and verify size and natural ordering
        Object[] array = set.toArray();
        assertEquals("Array length should match set size", 3, array.length);
        assertArrayEquals("Array should contain elements in sorted order",
                new Object[]{1, 2, 3}, array);

        // Ensure each call returns a new array instance
        Object[] secondArray = set.toArray();
        assertNotSame("Each toArray() call should return a new array", array, secondArray);

        // Modifying the returned array must not affect the underlying set
        array[0] = 99;
        assertFalse("Set should not contain the mutated value", set.contains(99));
        assertTrue("Original element should still be present", set.contains(1));
    }
}
