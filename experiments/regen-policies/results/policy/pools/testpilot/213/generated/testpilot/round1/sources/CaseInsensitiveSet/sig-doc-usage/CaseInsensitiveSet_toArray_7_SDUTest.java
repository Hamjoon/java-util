package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CaseInsensitiveSet#toArray()}.
 */
public class CaseInsensitiveSet_toArray_7_SDUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");
        // Adding a duplicate element with different case should not increase the size.
        set.add("apple");

        // Verify the set size reflects case‑insensitive uniqueness.
        assertEquals("Set should contain three unique elements", 3, set.size());

        // Convert the set to an array.
        Object[] array = set.toArray();

        // The array should have the same number of elements as the set.
        assertEquals("Array length should match set size", 3, array.length);

        // The array must contain the original strings preserving their case,
        // regardless of the order (sets are unordered).
        assertThat("Array should contain the original case‑preserved elements",
                array,
                Matchers.arrayContainingInAnyOrder("Apple", "banana", "Cherry"));

        // Modifying the returned array must not affect the set.
        array[0] = "changed";
        assertTrue("Set should still contain the original element 'Apple'",
                set.contains("Apple"));
        assertFalse("Set should not contain the modified value 'changed'",
                set.contains("changed"));

        // A subsequent call to toArray() must return a new array instance.
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray() should return a new array instance", array, secondArray);
        assertThat("Second array should still contain the original elements",
                secondArray,
                Matchers.arrayContainingInAnyOrder("Apple", "banana", "Cherry"));
    }
}
