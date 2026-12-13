package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_13_SBUTest {

    @Test
    public void testToArray() {
        // Populate a list with three integers
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // 1) Pass a zero‑length array – a new array of the correct size must be created
        Integer[] zeroLen = list.toArray(new Integer[0]);
        assertEquals("Array length should match list size", 3, zeroLen.length);
        assertArrayEquals("Array contents must match list elements", new Integer[]{10, 20, 30}, zeroLen);

        // 2) Pass a larger pre‑allocated array – the same array should be returned,
        //    first elements filled, next element set to null, remaining untouched
        Integer[] larger = new Integer[5];
        Integer[] returned = list.toArray(larger);
        assertSame("Returned array should be the same instance when it is large enough", larger, returned);
        assertArrayEquals("First three slots must contain list elements, rest null",
                new Integer[]{10, 20, 30, null, null}, returned);
        assertNull("Element immediately after the last list element must be null", returned[3]);

        // 3) Pass an array of a supertype – the result should be a correctly typed array
        Number[] numberArray = list.toArray(new Number[0]);
        assertArrayEquals("Supertype array must contain the same values", new Number[]{10, 20, 30}, numberArray);

        // 4) Verify behavior with an empty list
        ConcurrentList<String> empty = new ConcurrentList<>();
        String[] emptyArray = empty.toArray(new String[0]);
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);
    }
}
