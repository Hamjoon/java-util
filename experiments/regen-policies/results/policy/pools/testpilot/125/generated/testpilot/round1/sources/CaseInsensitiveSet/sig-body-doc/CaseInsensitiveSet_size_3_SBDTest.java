package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SBDTest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet and verify its size is zero
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a string and verify size increments
        set.add("Hello");
        assertEquals("Set should have size 1 after adding first element", 1, set.size());

        // Adding the same string with different case must not increase size
        set.add("hello");
        assertEquals("Case‑insensitive duplicate should not change size", 1, set.size());

        // Add a distinct string
        set.add("World");
        assertEquals("Set should have size 2 after adding a distinct element", 2, set.size());

        // Adding a case‑variant of the second element must not increase size
        set.add("WORLD");
        assertEquals("Case‑insensitive duplicate of second element should not change size", 2, set.size());
    }
}
