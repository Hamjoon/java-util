package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ConcurrentList_toArray_13_SUTest {

    @Test
    public void testToArray() {
        // Prepare a ConcurrentList with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("alpha", "bravo", "charlie"));

        // 1. Passing an array of length 0 – a new array of the correct size should be created
        String[] zeroLength = new String[0];
        String[] resultFromZero = list.toArray(zeroLength);
        assertNotSame("A new array should be returned when the supplied array is too small",
                zeroLength, resultFromZero);
        assertArrayEquals("Elements must be copied correctly into the new array",
                new String[]{"alpha", "bravo", "charlie"}, resultFromZero);
        assertEquals("Returned array should have the exact size of the list", 3, resultFromZero.length);

        // 2. Passing an array of the exact size – the same array instance should be returned
        String[] exactSize = new String[3];
        String[] resultExact = list.toArray(exactSize);
        assertSame("When the supplied array fits exactly, it should be returned",
                exactSize, resultExact);
        assertArrayEquals("Elements must be copied correctly into the supplied array",
                new String[]{"alpha", "bravo", "charlie"}, resultExact);

        // 3. Passing an array larger than needed – the same array should be returned,
        //    extra element after the list size must be set to null
        String[] larger = new String[5];
        // pre‑fill with sentinel values to ensure they are cleared
        Arrays.fill(larger, "sentinel");
        String[] resultLarger = list.toArray(larger);
        assertSame("When the supplied array is larger, it should be returned unchanged",
                larger, resultLarger);
        assertArrayEquals("First part of the array must contain the list elements",
                new String[]{"alpha", "bravo", "charlie", null, "sentinel"},
                resultLarger);
        // Verify that the element immediately after the last copied element is null
        assertNull("Element after the last copied element must be null", resultLarger[3]);
    }
}
