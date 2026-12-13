package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_toArray_13_STest {

    @Test
    public void testToArray() {
        // Prepare a ConcurrentList with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // -------------------------------------------------
        // 1) Zero‑length array – a new array of the correct size must be returned
        // -------------------------------------------------
        Integer[] zeroLength = list.toArray(new Integer[0]);
        assertNotNull(zeroLength);
        assertEquals(3, zeroLength.length);
        assertArrayEquals(new Integer[]{10, 20, 30}, zeroLength);

        // -------------------------------------------------
        // 2) Array larger than the list – the same array should be returned,
        //    elements filled, and the element immediately after the last
        //    collection element set to null (per Collection.toArray contract)
        // -------------------------------------------------
        Integer[] larger = new Integer[5];
        // initialise with sentinel values to verify they are overwritten / nulled
        for (int i = 0; i < larger.length; i++) {
            larger[i] = -1;
        }
        Integer[] resultLarge = list.toArray(larger);
        assertSame("Should return the supplied larger array", larger, resultLarge);
        assertArrayEquals(new Integer[]{10, 20, 30, null, null}, resultLarge);

        // -------------------------------------------------
        // 3) Array smaller than the list – a new array must be allocated
        // -------------------------------------------------
        Integer[] smaller = new Integer[2];
        Integer[] resultSmall = list.toArray(smaller);
        assertNotSame("Should allocate a new array when supplied one is too small", smaller, resultSmall);
        assertEquals(3, resultSmall.length);
        assertArrayEquals(new Integer[]{10, 20, 30}, resultSmall);
    }
}
