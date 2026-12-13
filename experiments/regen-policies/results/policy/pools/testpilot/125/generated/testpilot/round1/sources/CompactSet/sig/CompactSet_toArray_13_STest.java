package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class CompactSet_toArray_13_STest {

    @Test
    public void testToArray() {
        // Prepare a CompactSet with a known ordering
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1. Array of exact size – should be returned unchanged and contain all elements
        String[] exact = new String[3];
        String[] exactResult = set.toArray(exact);
        assertSame("When the supplied array is exactly the right size, the same array must be returned",
                exact, exactResult);
        assertThat("Exact‑size array must contain all set elements (order not guaranteed)",
                Arrays.asList(exactResult),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // 2. Array larger than needed – should be returned unchanged, element at size index set to null
        String[] larger = new String[5];
        // pre‑fill with sentinel values to ensure they are not overwritten beyond the null slot
        Arrays.fill(larger, "sentinel");
        String[] largerResult = set.toArray(larger);
        assertSame("When the supplied array is larger, the same array must be returned",
                larger, largerResult);
        assertThat("Larger array must still contain all set elements",
                Arrays.asList(largerResult).subList(0, 3),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertNull("Element immediately after the last populated slot must be null",
                largerResult[3]);
        // The remaining slot(s) should retain their original value (sentinel) – not required by spec,
        // but we verify they are untouched to ensure only the first null is written.
        assertEquals("sentinel", largerResult[4]);

        // 3. Array smaller than needed – a new array of the correct size must be allocated
        String[] smaller = new String[2];
        String[] smallerResult = set.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created",
                smaller, smallerResult);
        assertEquals("New array must have the exact size of the set", 3, smallerResult.length);
        assertThat("Newly allocated array must contain all set elements",
                Arrays.asList(smallerResult),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
    }
}
