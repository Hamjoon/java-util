package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CaseInsensitiveSet#toArray()}.
 */
public class CaseInsensitiveSet_toArray_7_STest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add values that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate, different case
        set.add("Banana");  // duplicate, different case
        set.add("Cherry");

        // The set should treat values case‑insensitively, so only three distinct entries remain.
        assertEquals("Set should contain three distinct elements", 3, set.size());

        // Convert to an array.
        Object[] array = set.toArray();

        // The array length must match the set size.
        assertEquals("Array length must equal set size", set.size(), array.length);

        // Verify that the array contains exactly the elements that are in the set,
        // regardless of order. The set keeps the first case version that was added.
        assertThat("Array contents", array, Matchers.arrayContainingInAnyOrder("Apple", "banana", "Cherry"));

        // Changing the returned array must not affect the original set (defensive copy).
        array[0] = "Modified";
        assertFalse("Set must not contain the modified value", set.contains("Modified"));
        // The original element should still be present.
        assertTrue("Original element must still be present", set.contains("Apple") || set.contains("apple"));
    }
}
