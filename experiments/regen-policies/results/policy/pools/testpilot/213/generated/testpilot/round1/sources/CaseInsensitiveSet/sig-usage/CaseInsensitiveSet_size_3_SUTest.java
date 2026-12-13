package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SUTest {

    @Test
    public void testSize() {
        // Create an empty case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Verify initial size is zero
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a value and check size increments
        set.add("Apple");
        assertEquals("Size should be 1 after adding first element", 1, set.size());

        // Adding the same value with different case must not increase size
        set.add("apple");
        assertEquals("Adding duplicate (case‑insensitive) should not change size", 1, set.size());

        // Add a distinct value
        set.add("Banana");
        assertEquals("Size should be 2 after adding a distinct element", 2, set.size());

        // Another case‑variant duplicate should still leave size unchanged
        set.add("APPLE");
        assertEquals("Adding another duplicate (different case) should not change size", 2, set.size());

        // Remove using a different case; size should decrement
        set.remove("BANANA");
        assertEquals("Removing element with different case should decrease size", 1, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("After clear, size should be 0", 0, set.size());
    }
}
