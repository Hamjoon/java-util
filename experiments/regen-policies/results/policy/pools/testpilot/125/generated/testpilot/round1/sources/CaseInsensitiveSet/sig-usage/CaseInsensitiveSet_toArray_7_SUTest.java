package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class CaseInsensitiveSet_toArray_7_SUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate of "Apple" ignoring case

        // The set should contain only two distinct elements
        assertEquals("Set should contain 2 distinct elements", 2, set.size());

        // Convert to an Object[] array
        Object[] array = set.toArray();

        // The array length must match the set size
        assertEquals("Array length must equal set size", set.size(), array.length);

        // Verify that the expected elements are present (case‑preserving as stored)
        assertTrue("Array should contain 'Apple'", Arrays.asList(array).contains("Apple"));
        assertTrue("Array should contain 'banana'", Arrays.asList(array).contains("banana"));

        // Ensure the returned array is a copy: mutating it must not affect the set
        array[0] = "Cherry";
        assertFalse("Modifying the array must not add 'Cherry' to the set", set.contains("Cherry"));
        // Original elements must still be present in the set
        assertTrue("Set must still contain 'Apple' (or its case‑insensitive form)",
                set.contains("Apple") || set.contains("apple"));
        assertTrue("Set must still contain 'banana'", set.contains("banana"));
    }
}
