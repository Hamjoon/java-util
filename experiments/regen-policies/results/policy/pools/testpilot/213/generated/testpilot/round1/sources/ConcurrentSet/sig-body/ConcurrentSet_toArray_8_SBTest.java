package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@link ConcurrentSet#toArray()} method.
 */
public class ConcurrentSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Create a set and add a mixture of non‑null values and a null.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        set.add("beta");

        // Convert to an array.
        Object[] array = set.toArray();

        // The array must contain exactly three elements.
        assertEquals("Array length should match set size", 3, array.length);

        // Convert to a list for easier assertions.
        List<Object> list = Arrays.asList(array);

        // Verify that the null value is present (i.e., NullSentinel was replaced).
        assertTrue("Array should contain a null element", list.contains(null));

        // Verify that the non‑null elements are present, order is not guaranteed.
        assertThat("Array should contain the added non‑null elements",
                list, Matchers.containsInAnyOrder("alpha", "beta", null));

        // Ensure that the original set still reports the correct size.
        assertEquals("Set size should remain unchanged", 3, set.size());
    }
}
