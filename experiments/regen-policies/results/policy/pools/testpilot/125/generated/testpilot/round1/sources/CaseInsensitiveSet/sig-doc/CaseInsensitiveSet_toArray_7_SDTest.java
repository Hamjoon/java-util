package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveSet#toArray()} method.
 */
public class CaseInsensitiveSet_toArray_7_SDTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");
        // Add duplicates using different case – they should not increase the size.
        set.add("apple");
        set.add("BANANA");

        // Verify that the set contains only the three distinct values.
        assertEquals("Set should contain three distinct elements", 3, set.size());

        // Convert the set to an array.
        Object[] array = set.toArray();

        // The array length must match the set size.
        assertEquals("Array length must equal set size", 3, array.length);

        // The original case of the first inserted value for each distinct key must be preserved.
        assertThat("Array must contain the original‑case strings, order not significant",
                array,
                Matchers.arrayContainingInAnyOrder("Apple", "banana", "Cherry"));

        // Every element in the returned array should be a String.
        for (Object element : array) {
            assertTrue("Array element should be a String", element instanceof String);
        }

        // Modifying the returned array must not affect the set.
        array[0] = "NewValue";
        assertTrue("Set should still contain the original value 'Apple'", set.contains("Apple"));
        assertFalse("Set should not contain the newly inserted value 'NewValue'", set.contains("NewValue"));
    }
}
