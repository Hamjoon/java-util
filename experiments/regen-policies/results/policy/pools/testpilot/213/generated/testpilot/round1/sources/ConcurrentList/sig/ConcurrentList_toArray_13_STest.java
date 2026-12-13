package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_13_STest {

    @Test
    public void testToArray() {
        // Prepare a ConcurrentList with three elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // -------------------------------------------------
        // 1) Pass a zero‑length array – a new array must be created
        // -------------------------------------------------
        Integer[] zeroLength = list.toArray(new Integer[0]);
        assertNotNull(zeroLength);
        assertEquals(3, zeroLength.length);
        assertArrayEquals(new Integer[]{10, 20, 30}, zeroLength);

        // -------------------------------------------------
        // 2) Pass a larger array – the same array instance must be returned,
        //    the element after the last list entry must be set to null,
        //    and the remaining slots must stay untouched.
        // -------------------------------------------------
        Integer[] larger = new Integer[5];
        // Fill with a sentinel value to verify it stays unchanged
        for (int i = 0; i < larger.length; i++) {
            larger[i] = -1;
        }
        Integer[] returnedLarge = list.toArray(larger);
        // The method should return the original array
        assertSame(larger, returnedLarge);
        // Verify contents: first three entries are the list elements,
        // the fourth entry is null (as per Collection.toArray contract),
        // the fifth entry remains the sentinel.
        assertArrayEquals(new Integer[]{10, 20, 30, null, -1}, larger);
        assertNull(larger[3]);

        // -------------------------------------------------
        // 3) Pass a smaller array – a new array of the correct size must be created.
        // -------------------------------------------------
        Integer[] smaller = new Integer[2];
        Integer[] returnedSmall = list.toArray(smaller);
        // Must be a different instance
        assertNotSame(smaller, returnedSmall);
        assertEquals(3, returnedSmall.length);
        assertArrayEquals(new Integer[]{10, 20, 30}, returnedSmall);
    }
}
