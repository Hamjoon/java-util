package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SBUTest {

    @Test
    public void testSize() {
        // Verify size on an empty set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add distinct elements (case‑insensitive)
        set.add("Apple");
        assertEquals(1, set.size());

        set.add("Banana");
        assertEquals(2, set.size());

        // Adding a duplicate with different case must not change size
        set.add("apple"); // same as "Apple" ignoring case
        assertEquals("Adding case‑insensitive duplicate should not increase size", 2, set.size());

        // Another case‑variant duplicate
        set.add("BANANA");
        assertEquals("Adding another case‑insensitive duplicate should not increase size", 2, set.size());

        // Add a new distinct element
        set.add("Cherry");
        assertEquals(3, set.size());

        // Removing using a different case reduces size
        set.remove("APPLE");
        assertEquals(2, set.size());

        // Clearing the set resets size to zero
        set.clear();
        assertEquals(0, set.size());
    }
}
