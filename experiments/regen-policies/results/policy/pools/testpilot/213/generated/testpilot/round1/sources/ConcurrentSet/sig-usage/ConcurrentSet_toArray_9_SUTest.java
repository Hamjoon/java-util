package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentSet_toArray_9_SUTest {

    @Test
    public void testToArray() {
        // Prepare a set with three distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1. Array exactly the right size – should be returned unchanged
        String[] exact = new String[3];
        String[] resultExact = set.toArray(exact);
        assertSame("Array of exact size should be returned", exact, resultExact);
        assertThat("Result should contain all set elements (any order)",
                Arrays.asList(resultExact),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // 2. Array larger than needed – should be returned unchanged with a trailing null
        String[] larger = new String[5];
        String[] resultLarger = set.toArray(larger);
        assertSame("Larger array should be returned unchanged", larger, resultLarger);
        // The first three slots must contain the set elements (order not guaranteed)
        assertThat("First three slots contain all set elements",
                Arrays.asList(resultLarger[0], resultLarger[1], resultLarger[2]),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        // The remaining slots must be null
        assertNull("Slot after last element must be null", resultLarger[3]);
        assertNull("Final slot must be null", resultLarger[4]);

        // 3. Array smaller than needed – a new array of the same component type should be created
        String[] tiny = new String[0];
        String[] resultTiny = set.toArray(tiny);
        assertNotSame("A new array should be created when supplied array is too small", tiny, resultTiny);
        assertEquals("New array should have the exact size of the set", 3, resultTiny.length);
        assertThat("New array must contain all set elements",
                Arrays.asList(resultTiny),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
    }
}
