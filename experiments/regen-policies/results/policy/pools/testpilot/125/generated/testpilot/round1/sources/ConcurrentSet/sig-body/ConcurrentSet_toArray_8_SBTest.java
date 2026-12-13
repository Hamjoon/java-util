package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class ConcurrentSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Arrange: create a ConcurrentSet and add a mix of non‑null and null elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        set.add("beta");

        // Act: retrieve the array representation
        Object[] result = set.toArray();

        // Assert: the array length matches the set size
        assertEquals("Array length should equal set size", 3, result.length);

        // Assert: the array contains exactly the elements we added, with null correctly restored
        assertThat("Array should contain all elements (order not guaranteed)",
                Arrays.asList(result),
                Matchers.containsInAnyOrder("alpha", null, "beta"));
    }
}
