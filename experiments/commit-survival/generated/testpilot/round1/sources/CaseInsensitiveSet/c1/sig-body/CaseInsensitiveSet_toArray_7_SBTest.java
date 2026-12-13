package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveSet#toArray()} implementation.
 */
public class CaseInsensitiveSet_toArray_7_SBTest {

    @Test
    public void testToArray() {
        // Arrange: create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("banana");
        set.add("CHERRY");
        // Adding a duplicate with different case must not increase the size.
        set.add("apple");

        // Act: obtain the array representation.
        Object[] array = set.toArray();

        // Assert: the array length reflects the unique elements only.
        assertEquals("Array length should match the number of unique case‑insensitive entries", 3, array.length);

        // The array must contain the original values (preserving the case used on first insertion)
        // order is not guaranteed, so we use an order‑agnostic matcher.
        assertThat("Array contents must match the set elements irrespective of order",
                array,
                Matchers.arrayContainingInAnyOrder("Apple", "banana", "CHERRY"));

        // Verify that mutating the returned array does not affect the set.
        array[0] = "MUTATED";
        assertTrue("Set should still contain the original element 'Apple' after array mutation",
                set.contains("Apple"));
        assertFalse("Set should not contain the mutated value", set.contains("MUTATED"));
    }
}
