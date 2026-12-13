package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableNavigableSet_toArray_11_STest {

    @Test
    public void testToArray() {
        // Create a SealableNavigableSet and populate it with unsorted elements
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();
        set.add(3);
        set.add(1);
        set.add(2);

        // Verify that toArray returns the elements in natural (sorted) order
        Object[] array = set.toArray();
        Object[] expected = new Object[]{1, 2, 3};
        assertArrayEquals("Array should contain elements in sorted order", expected, array);

        // Changing the returned array must not affect the set
        array[0] = 99;
        assertTrue("Original element 1 should still be present in the set", set.contains(1));
        assertFalse("Modified value 99 must not be present in the set", set.contains(99));

        // Seal the set and ensure toArray still works correctly after sealing
        set.seal();
        Object[] sealedArray = set.toArray();
        assertArrayEquals("Array after sealing should still contain sorted elements", expected, sealedArray);
    }
}
