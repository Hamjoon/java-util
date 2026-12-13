package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveSet#toArray()} method.
 */
public class CaseInsensitiveSet_toArray_7_SBUTest {

    @Test
    public void testToArray() {
        // Arrange: create a case‑insensitive set and add elements that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate of "Apple" in a different case
        set.add("Banana");  // duplicate of "banana" in a different case

        // Act: obtain the array representation.
        Object[] array = set.toArray();

        // Assert: the array should contain exactly the two distinct logical elements.
        assertEquals("Array length should reflect unique case‑insensitive entries", 2, array.length);
        // The underlying implementation preserves the original case of the first insertion.
        assertThat("Array contents should match the inserted values (order not guaranteed)",
                array, Matchers.arrayContainingInAnyOrder("Apple", "banana"));

        // Additional safety check: mutating the returned array must not affect the set.
        array[0] = "CHANGED";
        assertTrue("Set should still contain the original 'Apple' entry after external array mutation",
                set.contains("Apple"));
        assertFalse("Set should not contain the mutated value 'CHANGED'",
                set.contains("CHANGED"));
    }
}
