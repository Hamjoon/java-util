package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should succeed and increase the size
        boolean firstAdd = set.add("Hello");
        assertTrue("First addition of 'Hello' should return true", firstAdd);
        assertEquals("Set size should be 1 after first addition", 1, set.size());

        // Adding the same element with different case should be considered a duplicate
        boolean secondAdd = set.add("hello");
        assertFalse("Adding 'hello' (different case) should return false", secondAdd);
        assertEquals("Set size should remain 1 after duplicate addition", 1, set.size());

        // Adding a distinct element should succeed
        boolean thirdAdd = set.add("World");
        assertTrue("Adding a new element 'World' should return true", thirdAdd);
        assertEquals("Set size should be 2 after adding a distinct element", 2, set.size());

        // Adding another distinct element with mixed case
        boolean fourthAdd = set.add("wOrLd");
        assertFalse("Adding 'wOrLd' (different case) should return false", fourthAdd);
        assertEquals("Set size should remain 2 after duplicate case‑insensitive addition", 2, set.size());
    }
}
