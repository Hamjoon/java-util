package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class ConcurrentSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a set with a few distinct elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // First call to toArray()
        Object[] arr1 = set.toArray();
        assertEquals("Array length should match set size", set.size(), arr1.length);

        // Verify that every element added to the set appears in the array
        List<Object> list1 = Arrays.asList(arr1);
        assertTrue(list1.contains(1));
        assertTrue(list1.contains(2));
        assertTrue(list1.contains(3));

        // Mutating the returned array must not affect the original set
        arr1[0] = 99;
        assertTrue("Original element 1 must still be present in the set", set.contains(1));

        // A second call should return a new array instance
        Object[] arr2 = set.toArray();
        assertNotSame("Each call to toArray() should return a new array", arr1, arr2);

        // The second array must still contain the original elements
        List<Object> list2 = Arrays.asList(arr2);
        assertTrue(list2.containsAll(Arrays.asList(1, 2, 3)));
    }
}
