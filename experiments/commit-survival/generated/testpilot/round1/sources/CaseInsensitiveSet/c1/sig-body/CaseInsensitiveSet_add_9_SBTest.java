package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBTest {

    @Test
    public void testAdd() {
        // Create a case‑insensitive set for Strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should return true and increase the size
        assertTrue("First insertion of \"Hello\" should succeed", set.add("Hello"));
        assertEquals("Set size should be 1 after first insertion", 1, set.size());

        // Adding the same element with different case should be considered a duplicate
        // and therefore return false, leaving the size unchanged
        assertFalse("Second insertion of \"hello\" (different case) should be ignored", set.add("hello"));
        assertEquals("Set size should remain 1 after duplicate insertion", 1, set.size());

        // The set should report containment regardless of case
        assertTrue("Set should contain \"HELLO\" (case‑insensitive)", set.contains("HELLO"));
        assertTrue("Set should contain \"hello\" (original case)", set.contains("hello"));

        // Adding a completely different element should succeed
        assertTrue("Insertion of a distinct element \"World\" should succeed", set.add("World"));
        assertEquals("Set size should be 2 after adding a distinct element", 2, set.size());
        assertTrue("Set should contain the newly added element \"world\" (case‑insensitive)", set.contains("world"));
    }
}
