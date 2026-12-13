package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentList_toArray_13_STest {

    @Test
    public void testToArray() {
        // Prepare a list with three elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // -------------------------------------------------
        // 1) Array whose length exactly matches the list size
        // -------------------------------------------------
        Integer[] exact = new Integer[3];
        Integer[] resultExact = list.toArray(exact);
        // The same array instance should be returned
        assertSame("When the supplied array fits, the same array must be returned", exact, resultExact);
        // Contents must be copied correctly
        assertArrayEquals(new Integer[]{10, 20, 30}, resultExact);

        // -------------------------------------------------
        // 2) Array larger than the list size
        // -------------------------------------------------
        Integer[] larger = new Integer[5];
        // pre‑fill to verify that the method overwrites only needed slots
        larger[0] = -1;
        Integer[] resultLarger = list.toArray(larger);
        // The supplied larger array should be returned
        assertSame("When the supplied array is larger, it must be returned", larger, resultLarger);
        // Elements after the last list entry must be set to null (per List.toArray contract)
        assertArrayEquals(new Integer[]{10, 20, 30, null, null}, resultLarger);
        assertNull("The first slot after the copied elements must be null", resultLarger[3]);

        // -------------------------------------------------
        // 3) Array smaller than the list size
        // -------------------------------------------------
        Integer[] smaller = new Integer[2];
        Integer[] resultSmaller = list.toArray(smaller);
        // A new array must be allocated because the supplied one is too small
        assertNotSame("When the supplied array is too small, a new array must be created", smaller, resultSmaller);
        // The new array must contain all list elements
        assertArrayEquals(new Integer[]{10, 20, 30}, resultSmaller);
        // The runtime component type of the returned array must be Integer.class
        assertThat("Returned array must have the same component type as the supplied array",
                resultSmaller.getClass().getComponentType(), is((Object) Integer.class));
    }
}
