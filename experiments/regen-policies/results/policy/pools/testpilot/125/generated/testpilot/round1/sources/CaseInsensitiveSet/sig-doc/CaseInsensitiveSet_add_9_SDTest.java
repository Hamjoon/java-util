package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SDTest {

    @Test
    public void testAdd() {
        // Create an empty case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should succeed and return true
        assertTrue("First addition of \"Hello\" should return true", set.add("Hello"));
        assertEquals("Set size should be 1 after first addition", 1, set.size());

        // Adding the same element with identical case should be rejected (return false)
        assertFalse("Second addition of \"Hello\" (same case) should return false", set.add("Hello"));
        assertEquals("Set size should remain 1 after duplicate addition", 1, set.size());

        // Adding the same element with different case should also be rejected (case‑insensitive)
        assertFalse("Addition of \"hello\" (different case) should return false", set.add("hello"));
        assertEquals("Set size should still be 1 after case‑insensitive duplicate", 1, set.size());

        // The set should report containment regardless of case
        assertTrue("Set should contain \"HELLO\" (case‑insensitive lookup)", set.contains("HELLO"));

        // Null handling: first null addition should succeed, second should be rejected
        assertTrue("First addition of null should return true", set.add(null));
        assertEquals("Set size should be 2 after adding null", 2, set.size());
        assertFalse("Second addition of null should return false", set.add(null));
        assertEquals("Set size should remain 2 after duplicate null addition", 2, set.size());
    }
}
