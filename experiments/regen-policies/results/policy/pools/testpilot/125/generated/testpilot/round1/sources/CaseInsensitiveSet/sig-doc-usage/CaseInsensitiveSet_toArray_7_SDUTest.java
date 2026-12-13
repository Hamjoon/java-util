package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveSet#toArray()} method.
 */
public class CaseInsensitiveSet_toArray_7_SDUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate of "Apple" in a case‑insensitive sense

        // The set should contain only two distinct elements.
        assertEquals("Set should contain 2 distinct elements", 2, set.size());

        // Convert to an Object[] array.
        Object[] array = set.toArray();

        // Verify the array length matches the set size.
        assertEquals("Array length should match set size", set.size(), array.length);

        // Verify that each element is a String and that the original case is preserved.
        for (Object o : array) {
            assertTrue("Array elements must be instances of String", o instanceof String);
        }

        // The array should contain the original case strings, order is not guaranteed.
        assertThat("Array should contain the original case strings",
                array,
                Matchers.arrayContainingInAnyOrder("Apple", "banana"));
    }
}
