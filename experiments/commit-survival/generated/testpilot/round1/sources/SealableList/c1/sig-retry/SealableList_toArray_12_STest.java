package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_toArray_12_STest {

    @Test
    public void testToArray() {
        // Prepare a SealableList with two elements
        SealableList<String> list = new SealableList<String>();
        list.add("first");
        list.add("second");

        // -------------------------------------------------
        // Scenario 1: supplied array is of length 0 -> a new array is created
        // -------------------------------------------------
        String[] resultFromZero = list.toArray(new String[0]);
        assertNotNull("Resulting array must not be null", resultFromZero);
        assertEquals("Resulting array must have the same size as the list", 2, resultFromZero.length);
        assertArrayEquals("Array contents must match the list order", new String[]{"first", "second"}, resultFromZero);
        // The returned array must be a different instance than the zero‑length argument
        assertNotSame("Returned array should be a new instance when the supplied array is too small", new String[0], resultFromZero);

        // -------------------------------------------------
        // Scenario 2: supplied array is larger than the list -> the same array is returned
        // -------------------------------------------------
        String[] larger = new String[5];
        larger[0] = "old0";
        larger[1] = "old1";
        larger[2] = "old2";
        larger[3] = "unchanged";
        larger[4] = "also";

        String[] resultFromLarger = list.toArray(larger);
        // The method should return the same array instance that was passed in
        assertSame("When the supplied array is large enough, the same instance must be returned", larger, resultFromLarger);

        // Verify that the first two positions are overwritten with list elements
        assertEquals("first", resultFromLarger[0]);
        assertEquals("second", resultFromLarger[1]);

        // The element immediately after the last list element must be set to null
        assertNull("Element at index equal to list size must be null", resultFromLarger[2]);

        // Elements beyond that point must remain unchanged
        assertEquals("unchanged", resultFromLarger[3]);
        assertEquals("also", resultFromLarger[4]);
    }
}
