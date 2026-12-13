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
        // Create a ConcurrentSet and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Convert to an Object[] array
        Object[] array = set.toArray();

        // Verify the array length matches the set size
        assertEquals("Array length should match set size", 3, array.length);

        // Verify the array contains exactly the elements added, order is not guaranteed
        assertThat("Array should contain all set elements (any order)",
                Arrays.asList(array),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Ensure the returned array is a copy – mutating it must not affect the set
        array[0] = "delta";
        assertTrue("Set should still contain original element 'alpha' after array mutation",
                set.contains("alpha"));
        assertFalse("Set should not contain the mutated value 'delta'",
                set.contains("delta"));

        // Verify behavior on an empty set
        ConcurrentSet<Integer> emptySet = new ConcurrentSet<>();
        Object[] emptyArray = emptySet.toArray();
        assertNotNull("toArray on empty set should not return null", emptyArray);
        assertEquals("Empty set should produce an empty array", 0, emptyArray.length);
    }
}
