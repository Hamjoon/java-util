package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#toArray(Object[])}.
 */
public class ConcurrentSet_toArray_9_STest {

    @Test
    public void testToArray() {
        // Prepare a set with three distinct elements.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // -------------------------------------------------
        // 1) Pass a zero‑length array – a new array must be allocated.
        // -------------------------------------------------
        String[] zeroLen = set.toArray(new String[0]);
        assertEquals("Array length must match set size", 3, zeroLen.length);
        // Order is not defined for a Set, so we check contents irrespective of order.
        assertThat(zeroLen, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // -------------------------------------------------
        // 2) Pass a larger pre‑allocated array – the same array should be returned,
        //    the first N slots filled, the element after the last set to null,
        //    and any remaining slots left untouched.
        // -------------------------------------------------
        String[] larger = new String[5];
        larger[3] = "preserve";
        larger[4] = "preserve2";

        String[] returned = set.toArray(larger);
        // The method must return the supplied array when it is large enough.
        assertSame("Should return the supplied array when it fits", larger, returned);

        // Verify that the first three positions contain the set elements (order irrelevant).
        List<String> firstThree = Arrays.asList(returned[0], returned[1], returned[2]);
        assertThat(firstThree, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // The element immediately after the last populated slot must be null.
        assertNull("Element after the last populated slot must be null", returned[3]);

        // Slots beyond that must retain their original values.
        assertEquals("Slots beyond the null terminator must stay unchanged", "preserve2", returned[4]);
    }
}
