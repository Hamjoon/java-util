package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SBDUTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it with a mix of values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add(null);
        set.add("World");

        // Positive checks – same case, different case, and null
        assertTrue("Set should contain \"Hello\" (exact case)", set.contains("Hello"));
        assertTrue("Set should contain \"hello\" (different case)", set.contains("hello"));
        assertTrue("Set should contain \"HELLO\" (upper case)", set.contains("HELLO"));
        assertTrue("Set should contain null", set.contains(null));

        // Negative checks – absent string and non‑String object
        assertFalse("Set should not contain \"Goodbye\"", set.contains("Goodbye"));
        assertFalse("Set should not contain an Integer object", set.contains(123));

        // Verify that adding a differently‑cased duplicate does not create a new entry
        set.add("hELLo");
        assertEquals("Set size should remain 3 after adding a case‑insensitive duplicate", 3, set.size());
        assertTrue("Set should still contain \"hello\" after duplicate add", set.contains("hello"));
    }
}
