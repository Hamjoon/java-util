package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toArray(T1[])} implementation of {@link ConcurrentSet}.
 */
public class ConcurrentSet_toArray_9_SBUTest {

    @Test
    public void testToArray() {
        // Prepare a set containing two non‑null values and a null value.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        set.add("beta");

        // --------------------------------------------------------------
        // 1) Supplying an array that is larger than the set size.
        // --------------------------------------------------------------
        String[] large = new String[5];
        // Fill with a sentinel value so we can verify that only the
        // element directly after the last populated slot is overwritten.
        Arrays.fill(large, "placeholder");

        String[] resultLarge = set.toArray(large);

        // The method should return the same array instance when it is big enough.
        assertSame("When the supplied array is large enough, the same instance must be returned",
                large, resultLarge);

        // The first three positions must contain the three set elements (order is undefined).
        assertThat("Array must contain exactly the set elements (null included) in any order",
                Arrays.asList(resultLarge[0], resultLarge[1], resultLarge[2]),
                Matchers.containsInAnyOrder("alpha", "beta", null));

        // The element immediately after the last populated slot must be set to null.
        assertNull("The element after the last populated slot must be null", resultLarge[3]);

        // The remaining slots must stay untouched (still "placeholder").
        assertEquals("placeholder", resultLarge[4]);

        // --------------------------------------------------------------
        // 2) Supplying an array that is smaller than the set size.
        // --------------------------------------------------------------
        String[] small = new String[1];
        String[] resultSmall = set.toArray(small);

        // A new array should be allocated because the supplied one is too small.
        assertNotSame("A new array must be allocated when the supplied array is too small",
                small, resultSmall);

        // The new array length must equal the number of elements in the set.
        assertEquals("The newly allocated array must have the exact size of the set",
                3, resultSmall.length);

        // Verify that the new array contains the same elements (including null) in any order.
        assertThat("New array must contain exactly the set elements (null included)",
                Arrays.asList(resultSmall),
                Matchers.containsInAnyOrder("alpha", "beta", null));
    }
}
