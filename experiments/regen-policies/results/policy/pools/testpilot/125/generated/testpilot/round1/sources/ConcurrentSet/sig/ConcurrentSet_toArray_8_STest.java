package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class ConcurrentSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a ConcurrentSet and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Convert to array
        Object[] array = set.toArray();

        // Verify the array size matches the set size
        assertEquals(3, array.length);

        // Verify the array contains exactly the elements added, order is not guaranteed
        assertThat(Arrays.asList(array), Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Ensure the returned array is a snapshot – further modifications to the set do not affect it
        set.add("delta");
        assertEquals(3, array.length); // still the original size
        assertThat(Arrays.asList(array), Matchers.not(Matchers.hasItem("delta")));

        // Verify that each call returns a new array instance (no shared mutable state)
        Object[] secondArray = set.toArray();
        assertNotSame(array, secondArray);
        assertEquals(4, secondArray.length);
        assertThat(Arrays.asList(secondArray), Matchers.containsInAnyOrder("alpha", "beta", "gamma", "delta"));
    }
}
