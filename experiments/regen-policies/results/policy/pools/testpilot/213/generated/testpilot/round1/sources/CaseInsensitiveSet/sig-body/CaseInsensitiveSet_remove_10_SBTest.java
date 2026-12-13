package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and populate it with a mixed‑case element
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("Initial add should succeed", set.add("HelloWorld"));

        // Removing using a different case should succeed and return true
        assertTrue("remove should succeed for case‑insensitive match", set.remove("helloworld"));
        // The set should now be empty
        assertTrue("Set should be empty after removal", set.isEmpty());

        // Removing the same element again should return false (nothing to remove)
        assertFalse("remove should return false when element is absent", set.remove("HELLOWORLD"));

        // Adding a second element to verify that removal of a non‑existent element returns false
        assertTrue("Add second element", set.add("AnotherOne"));
        assertFalse("remove should return false for a value never added", set.remove("MissingValue"));
        // Ensure the existing element is still present
        assertTrue("Existing element should still be present", set.contains("AnotherOne"));
    }
}
