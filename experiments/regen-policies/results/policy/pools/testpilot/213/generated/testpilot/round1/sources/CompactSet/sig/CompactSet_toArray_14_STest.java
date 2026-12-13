package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class CompactSet_toArray_14_STest {

    @Test
    public void testToArray() {
        // Prepare a CompactSet with three distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1) Pass an array larger than the set size – the same array should be returned,
        //    the first 'size' slots filled with the set elements (order not guaranteed),
        //    and the element immediately after the last filled slot set to null.
        String[] larger = new String[5];
        String[] returnedLarge = set.toArray(larger);
        assertSame("When the supplied array is large enough, the same instance must be returned",
                larger, returnedLarge);
        // Verify that the first three entries contain the set elements (any order)
        assertThat("Array should contain all set elements",
                Arrays.asList(returnedLarge).subList(0, set.size()),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        // The slot after the last element must be null
        assertNull("Slot after the last element must be null", returnedLarge[3]);

        // 2) Pass an array smaller than the set size – a new array of the same runtime type must be created.
        String[] smaller = new String[2];
        String[] returnedSmall = set.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created",
                smaller, returnedSmall);
        assertEquals("New array length must equal the set size", set.size(), returnedSmall.length);
        // Verify that the new array contains all set elements (any order)
        assertThat("New array should contain all set elements",
                Arrays.asList(returnedSmall),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
    }
}
