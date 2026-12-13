package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveSet#toArray()} method.
 */
public class CaseInsensitiveSet_toArray_7_SBDUTest {

    @Test
    public void testToArray() {
        // Arrange: create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("CHERRY");
        // Adding duplicates with different case should not increase the size.
        set.add("apple");
        set.add("BANANA");

        // Act: obtain the array representation.
        Object[] array = set.toArray();

        // Assert: the array length must equal the logical size of the set (3).
        assertEquals("Array length should match set size", 3, array.length);

        // The array must contain the original case versions of the first inserted values.
        assertThat("Array should contain the original case strings",
                array,
                Matchers.arrayContainingInAnyOrder("Apple", "banana", "CHERRY"));

        // Modifying the returned array must not affect the set.
        array[0] = "modified";
        assertTrue("Set should still contain the original element after array mutation",
                set.contains("Apple"));
        assertFalse("Set should not contain the mutated value",
                set.contains("modified"));
    }
}
