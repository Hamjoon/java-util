package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentList_toArray_13_SBTest {

    @Test
    public void testToArray() {
        // Prepare a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("bravo");
        list.add("charlie");

        // 1. Exact‑size array – should be returned unchanged and contain the elements
        String[] exact = new String[3];
        String[] exactResult = list.toArray(exact);
        assertSame("When the supplied array is the exact size, the same instance must be returned", exact, exactResult);
        assertArrayEquals(new String[]{"alpha", "bravo", "charlie"}, exactResult);

        // 2. Larger array – should be returned unchanged, extra slots set to null
        String[] larger = new String[5];
        String[] largerResult = list.toArray(larger);
        assertSame("When the supplied array is larger than needed, the same instance must be returned", larger, largerResult);
        assertArrayEquals(new String[]{"alpha", "bravo", "charlie", null, null}, largerResult);

        // 3. Smaller array – a new array of the correct size must be allocated
        String[] smaller = new String[2];
        String[] smallerResult = list.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created", smaller, smallerResult);
        assertEquals("The new array must have the exact list size", 3, smallerResult.length);
        assertArrayEquals(new String[]{"alpha", "bravo", "charlie"}, smallerResult);
    }
}
