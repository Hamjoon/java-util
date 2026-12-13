package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_add_5_STest {

    @Test
    public void testAdd() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Adding a new element should return true and increase the size
        assertTrue("First addition of 'alpha' should succeed", set.add("alpha"));
        assertEquals("Size should be 1 after adding one element", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains("alpha"));

        // Adding the same element again should return false and leave the size unchanged
        assertFalse("Second addition of duplicate 'alpha' should fail", set.add("alpha"));
        assertEquals("Size should remain 1 after duplicate addition", 1, set.size());

        // Adding a different element should succeed
        assertTrue("Adding a distinct element 'beta' should succeed", set.add("beta"));
        assertEquals("Size should be 2 after adding a second distinct element", 2, set.size());
        assertTrue("Set should contain 'beta'", set.contains("beta"));

        // Verify that null can be added (CompactSet permits null values)
        assertTrue("Adding null for the first time should succeed", set.add(null));
        assertEquals("Size should be 3 after adding null", 3, set.size());
        assertTrue("Set should contain null", set.contains(null));

        // Adding null again should fail and not change the size
        assertFalse("Adding null a second time should fail", set.add(null));
        assertEquals("Size should remain 3 after duplicate null addition", 3, set.size());
    }
}
