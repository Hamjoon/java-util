package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBTest {

    @Test
    public void testAdd() {
        // Create a case‑insensitive set for Strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should succeed and increase the size
        assertTrue("First add of \"Hello\" must return true", set.add("Hello"));
        assertEquals("Size should be 1 after first add", 1, set.size());

        // Adding the same element with different case must be considered a duplicate
        assertFalse("Adding \"hello\" (different case) must return false", set.add("hello"));
        assertEquals("Size must remain 1 after duplicate add", 1, set.size());

        // Adding another distinct element should succeed
        assertTrue("Add of a different element \"World\" must return true", set.add("World"));
        assertEquals("Size should be 2 after adding a second distinct element", 2, set.size());

        // Adding null for the first time should succeed
        assertTrue("First add of null must return true", set.add(null));
        assertEquals("Size should be 3 after adding null", 3, set.size());

        // Adding null again should be considered a duplicate
        assertFalse("Second add of null must return false", set.add(null));
        assertEquals("Size must stay 3 after duplicate null add", 3, set.size());
    }
}
