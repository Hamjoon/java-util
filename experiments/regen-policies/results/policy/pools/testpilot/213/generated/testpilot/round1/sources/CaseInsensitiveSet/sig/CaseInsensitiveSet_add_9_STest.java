package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_STest {

    @Test
    public void testAdd() {
        // Create a CaseInsensitiveSet for Strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should succeed and increase the size
        assertTrue("First insertion of \"Hello\" should return true", set.add("Hello"));
        assertEquals("Size should be 1 after adding \"Hello\"", 1, set.size());

        // Adding the same word with different case should be considered a duplicate
        assertFalse("Insertion of \"hello\" (different case) should return false", set.add("hello"));
        assertEquals("Size should remain 1 after duplicate insertion", 1, set.size());

        // Adding another distinct element should succeed
        assertTrue("Insertion of \"World\" should return true", set.add("World"));
        assertEquals("Size should be 2 after adding \"World\"", 2, set.size());

        // Adding null should be allowed and increase the size
        assertTrue("First insertion of null should return true", set.add(null));
        assertEquals("Size should be 3 after adding null", 3, set.size());

        // Adding null again should be considered a duplicate
        assertFalse("Second insertion of null should return false", set.add(null));
        assertEquals("Size should remain 3 after duplicate null insertion", 3, set.size());
    }
}
