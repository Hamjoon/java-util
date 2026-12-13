package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class CaseInsensitiveSet_toArray_7_SBDTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with differing case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // duplicate of "Hello" ignoring case

        // The set should treat "Hello" and "HELLO" as the same element
        assertEquals("Set should contain only two distinct elements", 2, set.size());

        // Convert to array
        Object[] array = set.toArray();

        // Verify array length matches set size
        assertEquals("Array length should match set size", 2, array.length);

        // Verify that the original case of the first inserted element is preserved
        assertTrue("Array should contain the original \"Hello\" entry",
                Arrays.asList(array).contains("Hello"));
        assertTrue("Array should contain \"world\" entry",
                Arrays.asList(array).contains("world"));

        // Ensure the duplicate with different case is not present
        assertFalse("Array should not contain the duplicate \"HELLO\" entry",
                Arrays.asList(array).contains("HELLO"));

        // Optional: use Hamcrest to assert exact contents regardless of order
        assertThat("Array should contain exactly the expected elements",
                array, Matchers.arrayContainingInAnyOrder("Hello", "world"));
    }
}
