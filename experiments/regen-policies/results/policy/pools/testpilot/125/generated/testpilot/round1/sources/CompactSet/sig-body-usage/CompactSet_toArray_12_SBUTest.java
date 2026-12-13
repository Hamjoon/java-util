package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;

/**
 * Tests the {@link CompactSet#toArray()} implementation.
 */
public class CompactSet_toArray_12_SBUTest {

    @Test
    public void testToArray() {
        // ----- arrange -----
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // ----- act -----
        Object[] array = set.toArray();

        // ----- assert -----
        // The returned array must be non‑null and have the same size as the set.
        assertNotNull("toArray() returned null", array);
        assertEquals("Array length differs from set size", set.size(), array.length);

        // The array must contain exactly the elements that were added, order is not guaranteed.
        assertThat("Array does not contain the expected elements",
                Arrays.asList(array),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Modifying the returned array must not affect the original set.
        array[0] = "delta";
        assertTrue("Original set lost an element after array mutation", set.contains("alpha"));
        assertFalse("Set incorrectly contains a value that was only placed in the array", set.contains("delta"));

        // An empty CompactSet should yield an empty array.
        CompactSet<Integer> empty = new CompactSet<>();
        Object[] emptyArray = empty.toArray();
        assertNotNull("Empty set returned null array", emptyArray);
        assertEquals("Empty set should produce an empty array", 0, emptyArray.length);
    }
}
