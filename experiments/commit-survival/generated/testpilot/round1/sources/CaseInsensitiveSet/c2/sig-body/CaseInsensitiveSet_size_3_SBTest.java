package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SBTest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Verify initial size is zero
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a first element and verify size increments
        set.add("Hello");
        assertEquals("Set should have size 1 after adding one element", 1, set.size());

        // Add a second, distinct element
        set.add("world");
        assertEquals("Set should have size 2 after adding a second distinct element", 2, set.size());

        // Add a duplicate element differing only by case; size should not change
        set.add("HELLO");
        assertEquals("Adding a case‑insensitive duplicate should not change size", 2, set.size());

        // Add another distinct element with mixed case
        set.add("Java");
        assertEquals("Set should have size 3 after adding another distinct element", 3, set.size());

        // Verify that the set still reports the correct size after multiple operations
        set.add("java"); // duplicate of "Java" in different case
        assertEquals("Adding another case‑insensitive duplicate should keep size unchanged", 3, set.size());
    }
}
