package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.Arrays;

public class ConcurrentSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Create a ConcurrentSet and add a mix of non‑null and null elements
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        set.add("beta");

        // Convert to array
        Object[] result = set.toArray();

        // Verify the array length matches the set size
        assertEquals(set.size(), result.length);

        // Verify that the array contains exactly the elements we added,
        // with the null element correctly restored (sentinel replaced)
        assertThat(Arrays.asList(result), containsInAnyOrder("alpha", null, "beta"));
    }
}
