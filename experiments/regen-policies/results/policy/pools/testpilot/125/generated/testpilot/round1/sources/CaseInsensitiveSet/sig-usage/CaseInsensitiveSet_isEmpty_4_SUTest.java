package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Verify that a newly created set reports as empty
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Add an element (case-insensitive handling is irrelevant for emptiness)
        set.add("Hello");

        // Verify that the set is no longer empty
        assertFalse("Set with one element should not be empty", set.isEmpty());

        // Clear the set and verify it becomes empty again
        set.clear();
        assertTrue("Set after clear() should be empty", set.isEmpty());
    }
}
