package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

public class CaseInsensitiveSet_toArray_7_SBUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate of "Apple" in different case

        // Convert to array
        Object[] array = set.toArray();

        // The set should contain only two distinct elements
        assertEquals("Array length should reflect distinct case‑insensitive entries", 2, array.length);

        // Verify that the original values (preserving insertion case) are present
        List<Object> asList = Arrays.asList(array);
        assertThat("Array contents should match the set elements irrespective of order",
                asList, Matchers.containsInAnyOrder("Apple", "banana"));

        // Ensure the returned array is a shallow copy – mutating it does not affect the set
        array[0] = "changed";
        assertTrue("Original set should still contain 'Apple'", set.contains("Apple"));
        assertFalse("Set should not contain the mutated value 'changed'", set.contains("changed"));
    }
}
