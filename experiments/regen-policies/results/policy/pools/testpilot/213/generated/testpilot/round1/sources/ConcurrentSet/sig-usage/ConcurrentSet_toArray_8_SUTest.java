package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;

public class ConcurrentSet_toArray_8_SUTest {

    @Test
    public void testToArray() {
        // Create a set and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Convert to array
        Object[] array = set.toArray();

        // Basic sanity checks
        assertNotNull("toArray should not return null", array);
        assertEquals("Array length should match set size", 3, array.length);

        // Verify that all elements are present, order is not guaranteed
        assertThat("Array should contain all set elements",
                Arrays.asList(array),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Ensure the returned array is a copy – mutating it must not affect the set
        array[0] = "delta";
        assertFalse("Modifying the returned array must not affect the set",
                set.contains("delta"));
        // Original elements must still be present
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Also verify behavior on an empty set
        ConcurrentSet<Integer> emptySet = new ConcurrentSet<>();
        Object[] emptyArray = emptySet.toArray();
        assertNotNull("Empty set toArray should not return null", emptyArray);
        assertEquals("Empty set should produce an empty array", 0, emptyArray.length);
    }
}
