package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_add_5_SBUTest {

    @Test
    public void testAdd() {
        // Create a fresh CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Adding a new element should return true and increase size
        assertTrue("First addition of 'alpha' should return true", set.add("alpha"));
        assertEquals("Size should be 1 after adding 'alpha'", 1, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));

        // Adding the same element again should return false and not change size
        assertFalse("Second addition of duplicate 'alpha' should return false", set.add("alpha"));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());

        // Adding a different element
        assertTrue("Adding 'beta' should return true", set.add("beta"));
        assertEquals("Size should be 2 after adding 'beta'", 2, set.size());
        assertTrue("Set should contain 'beta'", set.contains("beta"));

        // Verify that the set now contains exactly the two distinct elements
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertFalse("Set should not contain 'gamma'", set.contains("gamma"));

        // Test null handling (CompactSet mirrors HashSet behavior, allowing null)
        assertTrue("First addition of null should return true", set.add(null));
        assertEquals("Size should be 3 after adding null", 3, set.size());
        assertTrue("Set should contain null", set.contains(null));

        // Adding null again should return false and not change size
        assertFalse("Second addition of null should return false", set.add(null));
        assertEquals("Size should remain 3 after duplicate null add", 3, set.size());
    }
}
