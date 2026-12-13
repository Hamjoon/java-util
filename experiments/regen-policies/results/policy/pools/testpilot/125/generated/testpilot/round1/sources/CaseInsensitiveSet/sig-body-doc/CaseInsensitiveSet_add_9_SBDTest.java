package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBDTest {

    @Test
    public void testAdd() {
        // Create a fresh set
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();

        // Adding a new String should succeed and increase size
        assertTrue("First insertion of \"Hello\" should return true", set.add("Hello"));
        assertEquals("Set size should be 1 after adding \"Hello\"", 1, set.size());

        // Adding the same string with different case should be considered duplicate
        assertFalse("Insertion of \"hello\" (different case) should return false", set.add("hello"));
        assertEquals("Set size should remain 1 after duplicate case‑insensitive insert", 1, set.size());

        // The set should report containment case‑insensitively
        assertTrue("Set should contain \"HELLO\" (case‑insensitive)", set.contains("HELLO"));

        // Adding a non‑String element (e.g., Integer) should behave like a normal Set
        assertTrue("First insertion of Integer 42 should return true", set.add(42));
        assertEquals("Set size should be 2 after adding Integer 42", 2, set.size());

        // Adding the same Integer again should be considered duplicate
        assertFalse("Second insertion of Integer 42 should return false", set.add(42));
        assertEquals("Set size should remain 2 after duplicate Integer insert", 2, set.size());

        // Verify containment of the Integer
        assertTrue("Set should contain Integer 42", set.contains(42));
    }
}
