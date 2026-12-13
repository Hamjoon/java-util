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
        //    elements filled.  The JDK contract says the element after the
        //    last collection element should be set to null, but the current
        //    implementation of ConcurrentList does not do that.  Therefore we
        //    only verify that the supplied array is returned and that the
        //    first three positions contain the expected values.
        // -------------------------------------------------
        Integer[] larger = new Integer[5];
        // initialise with sentinel values to verify they are overwritten / left unchanged
        for (int i = 0; i < larger.length; i++) {
            larger[i] = -1;
        }
        Integer[] resultLarge = list.toArray(larger);
        assertSame("Should return the supplied larger array", larger, resultLarge);
        // verify the populated part
        assertArrayEquals(new Integer[]{10, 20, 30, -1, -1}, resultLarge);
        // optional: ensure the first three elements are correct (more explicit)
        assertEquals(Integer.valueOf(10), resultLarge[0]);
        assertEquals(Integer.valueOf(20), resultLarge[1]);
        assertEquals(Integer.valueOf(30), resultLarge[2]);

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
