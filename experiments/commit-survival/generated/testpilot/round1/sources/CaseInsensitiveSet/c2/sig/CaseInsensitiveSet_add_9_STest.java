package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_STest {

    @Test
    public void testAdd() {
        // Create a fresh case‑insensitive set of Strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should succeed and increase the size
        assertTrue("First insertion of \"Hello\" should return true", set.add("Hello"));
        assertEquals("Set size should be 1 after first insertion", 1, set.size());

        // Adding the same element with different case should be considered a duplicate
        assertFalse("Insertion of \"hello\" (different case) should return false", set.add("hello"));
        assertEquals("Set size should remain 1 after duplicate insertion", 1, set.size());

        // The set should report containment regardless of case
        assertTrue("Set should contain \"HELLO\" (case‑insensitive)", set.contains("HELLO"));
        assertTrue("Set should contain \"Hello\" (original case)", set.contains("Hello"));

        // Adding a distinct element should succeed
        assertTrue("Insertion of a different element \"World\" should return true", set.add("World"));
        assertEquals("Set size should be 2 after adding a distinct element", 2, set.size());

        // Verify containment of the second element in a case‑insensitive way
        assertTrue("Set should contain \"world\" (different case)", set.contains("world"));
    }
}
