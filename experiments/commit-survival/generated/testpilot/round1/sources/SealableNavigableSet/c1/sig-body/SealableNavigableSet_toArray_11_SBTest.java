package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

public class SealableNavigableSet_toArray_11_SBTest {

    @Test
    public void testToArray() {
        // Prepare a sorted set with known elements
        NavigableSet<Integer> base = new TreeSet<>();
        base.add(3);
        base.add(1);
        base.add(2); // TreeSet will keep them in natural order: 1,2,3

        // Wrap it with SealableNavigableSet
        SealableNavigableSet<Integer> sealableSet = new SealableNavigableSet<>(base);

        // Invoke toArray()
        Object[] array = sealableSet.toArray();

        // Verify the array length matches the set size
        assertEquals("Array length should match set size", 3, array.length);

        // Verify the contents and order are exactly as expected
        assertArrayEquals("Array contents should be the sorted elements of the set",
                new Object[]{1, 2, 3}, array);

        // Changing the returned array must not affect the underlying set
        array[0] = 99;
        assertTrue("Original set should still contain 1 after array mutation", sealableSet.contains(1));
        assertFalse("Original set should not contain 99 after array mutation", sealableSet.contains(99));
    }
}
