package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should succeed and return true
        assertTrue("First add should return true", set.add("Hello"));

        // Adding the same element with different case should be considered a duplicate
        // and therefore return false
        assertFalse("Adding duplicate (different case) should return false", set.add("hello"));

        // The set must report that it contains the element regardless of case
        assertTrue("Set should contain element in different case", set.contains("HELLO"));

        // After the duplicate attempt the size must still be 1
        assertEquals("Set size should be 1 after duplicate add", 1, set.size());

        // Adding a completely different element should succeed
        assertTrue("Adding a new distinct element should return true", set.add("World"));
        assertEquals("Set size should be 2 after adding distinct element", 2, set.size());

        // Verify the new element is also case‑insensitive
        assertTrue("Set should contain the newly added element in different case", set.contains("world"));
    }
}
