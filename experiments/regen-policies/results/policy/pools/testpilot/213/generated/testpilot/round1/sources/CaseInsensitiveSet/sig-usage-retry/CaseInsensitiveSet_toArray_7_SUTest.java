package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveSet_toArray_7_SUTest {

    @Test
    public void testToArray() {
        // Arrange: create a case‑insensitive set and add elements that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("world");
        set.add("HELLO");   // duplicate of "Hello" ignoring case
        set.add("World");   // duplicate of "world" ignoring case

        // Act: obtain the array representation
        Object[] array = set.toArray();

        // Assert: the array should contain exactly the two distinct logical elements
        assertEquals("Array length should reflect unique case‑insensitive entries", 2, array.length);
        // The actual stored values should be the first inserted forms ("Hello" and "world")
        assertThat("Array contents should match the inserted values (order not guaranteed)",
                array, arrayContainingInAnyOrder("Hello", "world"));

        // Verify the returned array is a copy – mutating it must not affect the set
        array[0] = "changed";
        assertFalse("Modifying the returned array must not affect the set",
                set.contains("changed"));
        // The original elements must still be present
        assertTrue(set.contains("Hello"));
        assertTrue(set.contains("world"));
    }
}
