package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SealableSet#toArray(Object[])}.
 */
public class SealableSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Create a SealableSet and populate it with two distinct values.
        // SealableSet is not a generic type, so we use the raw type here.
        SealableSet set = new SealableSet();
        set.add("alpha");
        set.add("beta");

        // 1) Pass an array whose length exactly matches the set size.
        String[] exact = new String[2];
        String[] returnedExact = set.toArray(exact);

        // The same array instance should be returned.
        assertSame("When the supplied array is big enough, the same array must be returned",
                exact, returnedExact);
        // The array must contain both elements, order is not guaranteed.
        assertThat("Array must contain the set elements (any order)",
                returnedExact, Matchers.arrayContainingInAnyOrder("alpha", "beta"));

        // 2) Pass an array that is larger than the set size.
        String[] larger = new String[5];
        // Fill with a sentinel to ensure we can detect the null termination.
        for (int i = 0; i < larger.length; i++) larger[i] = "sentinel";

        String[] returnedLarger = set.toArray(larger);

        // The same array instance should be returned.
        assertSame("When the supplied array is larger, the same array must be returned",
                larger, returnedLarger);
        // The first two positions must hold the set elements (any order).
        assertThat("First part of the larger array must contain the set elements",
                new String[]{returnedLarger[0], returnedLarger[1]},
                Matchers.arrayContainingInAnyOrder("alpha", "beta"));
        // The element immediately after the last populated slot must be null.
        assertNull("The element after the last populated slot must be null",
                returnedLarger[2]);
        // The remaining slots must retain their original values (sentinel) – this is the
        // contract of java.util.Collection#toArray(T[]).
        assertEquals("sentinel", returnedLarger[3]);
        assertEquals("sentinel", returnedLarger[4]);
    }
}
