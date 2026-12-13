package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class ConcurrentSet_toArray_9_STest {

    @Test
    public void testToArray() {
        // Prepare a set with three distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // -------------------------------------------------
        // 1. Array whose length exactly matches the set size
        // -------------------------------------------------
        String[] exact = new String[3];
        String[] resultExact = set.toArray(exact);

        // The same array instance must be returned
        assertSame("When the supplied array is exactly the right size, the same array should be returned",
                exact, resultExact);
        // The array must contain all set elements (order is not guaranteed)
        assertThat(Arrays.asList(resultExact),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // -------------------------------------------------
        // 2. Array larger than the set size
        // -------------------------------------------------
        String[] larger = new String[5];
        larger[4] = "unchanged"; // sentinel value to verify it stays untouched
        String[] resultLarger = set.toArray(larger);

        // The same larger array instance must be returned
        assertSame("When the supplied array is larger than needed, the same array should be returned",
                larger, resultLarger);
        // The element immediately after the last populated slot must be set to null
        assertNull("Element after the last set element must be null", resultLarger[3]);
        // The original sentinel value must remain at index 4
        assertEquals("Sentinel value at index 4 must remain unchanged", "unchanged", resultLarger[4]);
        // First three slots must contain the set elements (order not guaranteed)
        assertThat(Arrays.asList(resultLarger).subList(0, 3),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // -------------------------------------------------
        // 3. Array smaller than the set size
        // -------------------------------------------------
        String[] smaller = new String[2];
        String[] resultSmaller = set.toArray(smaller);

        // A new array must be created because the supplied one is too small
        assertNotSame("When the supplied array is too small, a new array must be created",
                smaller, resultSmaller);
        // The new array length must equal the set size
        assertEquals("New array length must match the set size", 3, resultSmaller.length);
        // It must contain all set elements
        assertThat(Arrays.asList(resultSmaller),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
    }
}
