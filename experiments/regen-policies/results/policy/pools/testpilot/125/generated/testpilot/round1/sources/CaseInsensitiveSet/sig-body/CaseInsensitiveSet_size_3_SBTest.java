package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SBTest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet and verify initial size
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a first element and verify size increments
        set.add("Apple");
        assertEquals("Size should be 1 after adding 'Apple'", 1, set.size());

        // Add a second, distinct element
        set.add("Banana");
        assertEquals("Size should be 2 after adding 'Banana'", 2, set.size());

        // Add a duplicate element differing only by case; size should not change
        set.add("apple");
        assertEquals("Size should remain 2 after adding case‑insensitive duplicate 'apple'", 2, set.size());

        // Remove an element using a different case; size should decrement
        set.remove("BANANA");
        assertEquals("Size should be 1 after removing 'BANANA'", 1, set.size());

        // Remove the remaining element and verify size returns to zero
        set.remove("ApPlE");
        assertEquals("Size should be 0 after removing the last element", 0, set.size());
    }
}
