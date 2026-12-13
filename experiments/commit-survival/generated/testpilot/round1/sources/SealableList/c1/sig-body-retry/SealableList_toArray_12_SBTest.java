package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_toArray_12_SBTest {

    @SuppressWarnings("unchecked")
    @Test
    public void testToArray() {
        // Prepare a SealableList with three elements
        SealableList list = new SealableList();
        list.add("a");
        list.add("b");
        list.add("c");

        // 1. Array larger than the list – should be returned unchanged,
        //    with the extra slots set to null.
        String[] larger = new String[5];
        // pre‑fill to ensure they are overwritten correctly
        for (int i = 0; i < larger.length; i++) larger[i] = "pre";
        String[] resultLarger = list.toArray(larger);
        assertSame("When the supplied array is large enough, the same instance must be returned",
                larger, resultLarger);
        assertArrayEquals("Array should contain list elements followed by nulls",
                new String[]{"a", "b", "c", null, null},
                resultLarger);

        // 2. Array exactly the size of the list – should be returned unchanged.
        String[] exact = new String[3];
        String[] resultExact = list.toArray(exact);
        assertSame("Exact‑size array must be returned unchanged", exact, resultExact);
        assertArrayEquals("Exact‑size array should contain the list elements",
                new String[]{"a", "b", "c"},
                resultExact);

        // 3. Array smaller than the list – a new array must be created.
        String[] smaller = new String[2];
        String[] resultSmaller = list.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created",
                smaller, resultSmaller);
        assertEquals("New array must have the same length as the list", 3, resultSmaller.length);
        assertArrayEquals("New array must contain the list elements",
                new String[]{"a", "b", "c"},
                resultSmaller);
    }
}
