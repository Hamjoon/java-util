package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.Arrays;

public class ConcurrentSet_toArray_9_SBTest {

    @Test
    public void testToArray() {
        // Create a set containing a non‑null element and a null element.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);

        // 1. Pass an array of length 0 – the method must allocate a new array of the correct size.
        String[] resultZero = set.toArray(new String[0]);
        assertEquals(2, resultZero.length);
        // Order is not guaranteed, so we check that both expected values are present.
        assertThat(Arrays.asList(resultZero), containsInAnyOrder("alpha", null));

        // 2. Pass an array that is exactly the required size – the same array should be returned.
        String[] exactArray = new String[2];
        String[] resultExact = set.toArray(exactArray);
        assertSame(exactArray, resultExact);
        assertThat(Arrays.asList(resultExact), containsInAnyOrder("alpha", null));
        // No extra null terminator should be written because the array length equals the set size.
        // (the element at index 2 does not exist, so nothing to check).

        // 3. Pass a larger array – the method must fill the first 'size' slots,
        // write a null terminator at position 'size', and leave the remaining slots untouched.
        String[] largerArray = new String[] { "x", "y", "z", "w", "v" };
        String[] resultLarger = set.toArray(largerArray);
        assertSame(largerArray, resultLarger);
        // The first two slots must contain the set elements (order not guaranteed).
        assertThat(Arrays.asList(resultLarger[0], resultLarger[1]), containsInAnyOrder("alpha", null));
        // The slot immediately after the filled elements must be null (terminator).
        assertNull(resultLarger[2]);
        // The remaining slots must retain their original values.
        assertEquals("w", resultLarger[3]);
        assertEquals("v", resultLarger[4]);
    }
}
