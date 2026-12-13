package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SUTest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Empty set should have size 0
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a value in lower case
        set.add("Apple");
        assertEquals("Size should be 1 after adding first element", 1, set.size());

        // Adding the same value with different case must not increase size
        set.add("apple");
        assertEquals("Size should remain 1 when adding case‑insensitive duplicate", 1, set.size());

        // Add a distinct value
        set.add("Banana");
        assertEquals("Size should be 2 after adding a second distinct element", 2, set.size());

        // Adding a case‑insensitive duplicate of the second element
        set.add("BANANA");
        assertEquals("Size should remain 2 when adding case‑insensitive duplicate of second element", 2, set.size());

        // Add a third distinct value
        set.add("Cherry");
        assertEquals("Size should be 3 after adding third distinct element", 3, set.size());

        // Remove an element using a different case; size should decrease
        set.remove("APPLE");
        assertEquals("Size should be 2 after removing an element case‑insensitively", 2, set.size());

        // Clear the set and verify size is zero again
        set.clear();
        assertEquals("Size should be 0 after clearing the set", 0, set.size());
    }
}
