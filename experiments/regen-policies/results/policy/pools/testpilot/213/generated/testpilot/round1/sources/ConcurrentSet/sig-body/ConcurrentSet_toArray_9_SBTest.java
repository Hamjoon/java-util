package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.arrayContainingInAnyOrder;
import static org.hamcrest.Matchers.is;

public class ConcurrentSet_toArray_9_SBTest {

    @Test
    public void testToArray() {
        // Create a set and add elements, including a null value.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add(null);
        set.add("b");

        // 1. Pass a zero‑length array – a new array of the correct size must be created.
        String[] zeroLength = new String[0];
        String[] resultFromZero = set.toArray(zeroLength);
        assertNotSame("A new array should be allocated when the supplied array is too small",
                zeroLength, resultFromZero);
        assertEquals("Result array should have exactly three elements", 3, resultFromZero.length);
        assertThat("Result must contain all set elements (order not guaranteed)",
                resultFromZero, arrayContainingInAnyOrder("a", null, "b"));

        // 2. Pass an array larger than the set – the same array should be returned,
        //    the element immediately after the last filled slot must be set to null.
        String[] larger = new String[5];
        // Fill with a sentinel value to ensure we can detect unchanged slots.
        for (int i = 0; i < larger.length; i++) larger[i] = "UNCHANGED";
        String[] resultFromLarger = set.toArray(larger);
        assertSame("When the supplied array is large enough, the same instance must be returned",
                larger, resultFromLarger);
        // The first three positions contain the set elements (order not guaranteed).
        assertThat("Result must contain all set elements (order not guaranteed)",
                resultFromLarger, arrayContainingInAnyOrder("a", null, "b"));
        // The slot right after the last element must be null.
        assertThat("Slot after the last element must be null", resultFromLarger[3], is((String) null));
        // The remaining slots should stay unchanged (the implementation does not clear them).
        assertThat("Remaining slots should retain their original value", resultFromLarger[4], is("UNCHANGED"));
    }
}
