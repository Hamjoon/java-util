package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBDUTest {

    @Test
    public void testAdd() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();

        // Adding a new string should succeed and return true
        assertTrue("First add of \"Hello\" should return true", set.add("Hello"));
        assertEquals("Set size should be 1 after adding \"Hello\"", 1, set.size());
        assertTrue("Set should contain \"Hello\"", set.contains("Hello"));

        // Adding the same string with different case should be ignored (case‑insensitive)
        assertFalse("Adding \"hello\" (different case) should return false", set.add("hello"));
        assertEquals("Set size should remain 1 after case‑insensitive duplicate", 1, set.size());

        // The original element's case must be preserved
        assertEquals("Original element case must be preserved", "Hello", set.iterator().next());

        // Null handling – first null addition succeeds
        assertTrue("First add of null should return true", set.add(null));
        assertEquals("Set size should be 2 after adding null", 2, set.size());
        assertTrue("Set should contain null", set.contains(null));

        // Adding null again should be ignored
        assertFalse("Adding null a second time should return false", set.add(null));
        assertEquals("Set size should remain 2 after duplicate null", 2, set.size());

        // Non‑String element should behave like a normal set
        assertTrue("Adding an Integer should return true", set.add(123));
        assertEquals("Set size should be 3 after adding Integer", 3, set.size());
        assertTrue("Set should contain the Integer 123", set.contains(123));

        // Adding a distinct string works
        assertTrue("Adding a new string \"World\" should return true", set.add("World"));
        assertEquals("Set size should be 4 after adding \"World\"", 4, set.size());

        // Adding the same string with different case should be ignored again
        assertFalse("Adding \"WORLD\" (different case) should return false", set.add("WORLD"));
        assertEquals("Set size should remain 4 after case‑insensitive duplicate of \"World\"", 4, set.size());
    }
}
