package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConcurrentList_toArray_13_SUTest {

    @Test
    public void testToArray() {
        // Prepare a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("x");
        list.add("y");
        list.add("z");

        // 1) Array whose length exactly matches the list size – should be returned unchanged
        String[] exact = new String[3];
        String[] resultExact = list.toArray(exact);
        assertSame("When the supplied array length equals the list size, the same array should be returned",
                exact, resultExact);
        assertArrayEquals(new String[]{"x", "y", "z"}, resultExact);

        // 2) Array larger than the list – should be returned unchanged and null‑terminated
        String[] larger = new String[5];
        String[] resultLarger = list.toArray(larger);
        assertSame("When the supplied array is larger, the same array should be returned",
                larger, resultLarger);
        assertArrayEquals(new String[]{"x", "y", "z", null, null}, resultLarger);
        assertNull("The element immediately after the last list element must be null", resultLarger[3]);

        // 3) Array smaller than the list – a new array of the correct size must be created
        String[] smaller = new String[2];
        String[] resultSmaller = list.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created",
                smaller, resultSmaller);
        assertEquals("The new array must have the same size as the list", 3, resultSmaller.length);
        assertArrayEquals(new String[]{"x", "y", "z"}, resultSmaller);

        // 4) Verify that the returned arrays are independent copies
        list.add("newElement");
        assertEquals("List should now contain four elements", 4, list.size());
        assertEquals("The previously returned exact‑size array must remain unchanged",
                3, resultExact.length);
        assertEquals("First element of the previously returned array must still be 'x'",
                "x", resultExact[0]);

        // 5) Empty list conversion
        ConcurrentList<Integer> empty = new ConcurrentList<>();
        Integer[] emptyArray = empty.toArray(new Integer[0]);
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);
    }
}
