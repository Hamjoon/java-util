package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

public class SealableNavigableSet_toArray_12_STest {

    @Test
    public void testToArray() {
        // Create a SealableNavigableSet with a natural ordering (TreeSet)
        SealableNavigableSet<String> set = new SealableNavigableSet<String>(new TreeSet<String>());
        set.add("b");
        set.add("a");
        set.add("c"); // set now contains ["a","b","c"] in sorted order

        // 1. Pass a zero‑length array – a new array of the correct size should be created
        String[] resultZero = set.toArray(new String[0]);
        assertEquals(3, resultZero.length);
        assertArrayEquals(new String[]{"a", "b", "c"}, resultZero);

        // 2. Pass an array whose length exactly matches the set size – the same array should be returned
        String[] exact = new String[3];
        String[] resultExact = set.toArray(exact);
        assertSame("Should return the supplied array when it fits exactly", exact, resultExact);
        assertArrayEquals(new String[]{"a", "b", "c"}, resultExact);

        // 3. Pass a larger array – the same array should be returned,
        //    elements filled, the element after the last set to null, and the rest unchanged
        String[] larger = new String[5];
        larger[3] = "x";
        larger[4] = "y";
        String[] resultLarger = set.toArray(larger);
        assertSame("Should return the supplied array when it is larger than needed", larger, resultLarger);
        assertEquals("a", resultLarger[0]);
        assertEquals("b", resultLarger[1]);
        assertEquals("c", resultLarger[2]);
        assertNull("Element immediately after the last should be null", resultLarger[3]);
        // Elements beyond the null marker must remain unchanged
        assertEquals("y", resultLarger[4]);
    }
}
