package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveSet#toArray()} method.
 */
public class CaseInsensitiveSet_toArray_7_SBTest {

    @Test
    public void testToArray() {
        // Arrange: create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate of "Apple" in different case – should be ignored

        // Act: obtain the array representation.
        Object[] array = set.toArray();

        // Assert: the array length must equal the logical size of the set.
        assertEquals("Array length should match set size", 2, array.length);

        // The array should contain the original elements (preserving the case of the first insertion).
        assertThat("Array contents", array, Matchers.arrayContainingInAnyOrder("Apple", "banana"));

        // Verify that the returned array is a copy – mutating it must not affect the set.
        array[0] = "CHANGED";
        assertTrue("Set should still contain original 'Apple'", set.contains("Apple"));
        assertFalse("Set should not contain the mutated value", set.contains("CHANGED"));
    }
}
