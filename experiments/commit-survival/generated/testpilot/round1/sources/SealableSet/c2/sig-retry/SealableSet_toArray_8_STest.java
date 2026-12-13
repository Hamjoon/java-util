package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a SealableSet and populate it
        // SealableSet is not generic in this version, so use the raw type
        SealableSet set = new SealableSet();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1. toArray(T[] a) with a zero‑length array – should allocate a new array of exact size
        String[] zeroLen = new String[0];
        String[] resultZero = set.toArray(zeroLen);
        assertNotSame("A new array should be created when the supplied array is too small", zeroLen, resultZero);
        assertEquals("Result array should have the same size as the set", set.size(), resultZero.length);
        assertThat("Result array must contain exactly the set elements (order not guaranteed)",
                resultZero, arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // 2. toArray(T[] a) with a larger array – should return the same array, fill elements, then null‑terminate
        String[] larger = new String[5];
        // pre‑fill with sentinel values to ensure they are overwritten correctly
        larger[0] = "sentinel0";
        larger[1] = "sentinel1";
        larger[2] = "sentinel2";
        larger[3] = "sentinel3";
        larger[4] = "sentinel4";

        String[] resultLarger = set.toArray(larger);
        assertSame("When the supplied array is large enough, the same array instance must be returned", larger, resultLarger);
        // The first three positions must contain the set elements (order not guaranteed)
        assertThat("First three slots must contain the set elements",
                java.util.Arrays.copyOf(resultLarger, set.size()),
                arrayContainingInAnyOrder("alpha", "beta", "gamma"));
        // The element immediately after the last populated slot must be null
        assertNull("Element after the last populated slot must be null", resultLarger[set.size()]);
        // Remaining slots must stay null (they were overwritten by the null terminator)
        assertNull("Remaining slots after the null terminator must be null", resultLarger[set.size() + 1]);

        // 3. toArray(T[] a) with a smaller array – should allocate a new array of exact size
        String[] smaller = new String[2];
        String[] resultSmaller = set.toArray(smaller);
        assertNotSame("A new array must be created when the supplied array is too small", smaller, resultSmaller);
        assertEquals("Result array should have the same size as the set", set.size(), resultSmaller.length);
        assertThat("Result array must contain exactly the set elements (order not guaranteed)",
                resultSmaller, arrayContainingInAnyOrder("alpha", "beta", "gamma"));
    }
}
