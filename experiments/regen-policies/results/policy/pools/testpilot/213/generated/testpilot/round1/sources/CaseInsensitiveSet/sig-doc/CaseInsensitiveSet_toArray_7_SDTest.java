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
        // Arrange: create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("world");
        // Adding a duplicate with different case should not increase the size.
        set.add("HELLO");

        // Act: obtain the array representation.
        Object[] array = set.toArray();

        // Assert: the array length must equal the set size (2).
        assertEquals("Array length should match set size", set.size(), array.length);

        // The original case of the first inserted value must be preserved.
        // Use Hamcrest to verify both expected values are present, regardless of order.
        assertThat("Array should contain the original case strings",
                java.util.Arrays.asList(array),
                Matchers.containsInAnyOrder("Hello", "world"));

        // Ensure the returned array is a shallow copy – mutating it does not affect the set.
        array[0] = "changed";
        assertTrue("Set should still contain the original 'Hello' after array mutation",
                set.contains("Hello"));
        assertFalse("Set should not contain the mutated value",
                set.contains("changed"));
    }
}
