package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#toArray(T1[])}.
 */
public class ConcurrentSet_toArray_9_SBUTest {

    @Test
    public void testToArray() {
        // Create a set containing two non‑null values and a null.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        set.add("beta");

        // -------------------------------------------------
        // 1. Pass a zero‑length array – the method must allocate a new array.
        // -------------------------------------------------
        String[] zeroLength = set.toArray(new String[0]);
        assertEquals("Array length should match set size", 3, zeroLength.length);
        List<String> zeroList = Arrays.asList(zeroLength);
        assertThat("Array contents must contain all elements (order irrelevant)",
                zeroList, Matchers.containsInAnyOrder("alpha", null, "beta"));

        // -------------------------------------------------
        // 2. Pass a larger array – the same array should be returned,
        //    the element at index size must be set to null,
        //    and any trailing elements must stay untouched.
        // -------------------------------------------------
        String[] larger = new String[5];
        larger[3] = "preserve";
        larger[4] = "preserve2";

        String[] largerReturned = set.toArray(larger);
        assertSame("When the supplied array is large enough, the same instance must be returned",
                larger, largerReturned);
        assertEquals("Returned array must keep its original length", 5, largerReturned.length);

        List<String> firstThree = Arrays.asList(largerReturned).subList(0, 3);
        assertThat("First three slots must contain the set elements (order irrelevant)",
                firstThree, Matchers.containsInAnyOrder("alpha", null, "beta"));

        assertNull("Slot at index size must be set to null per contract", largerReturned[3]);
        assertEquals("Trailing slots beyond size+1 must remain unchanged",
                "preserve2", largerReturned[4]);

        // -------------------------------------------------
        // 3. Pass an array whose length exactly matches the set size.
        //    The same array should be returned, filled with the elements.
        // -------------------------------------------------
        String[] exact = new String[3];
        String[] exactReturned = set.toArray(exact);
        assertSame("When the supplied array length equals the set size, the same instance must be returned",
                exact, exactReturned);
        List<String> exactList = Arrays.asList(exactReturned);
        assertThat("Exact‑size array must contain all set elements (order irrelevant)",
                exactList, Matchers.containsInAnyOrder("alpha", null, "beta"));
    }
}
