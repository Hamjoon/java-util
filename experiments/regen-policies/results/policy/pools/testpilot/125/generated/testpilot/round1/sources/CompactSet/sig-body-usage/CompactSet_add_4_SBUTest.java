package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_add_4_SBUTest {

    @Test
    public void testAdd() {
        CompactSet<String> set = new CompactSet<>();

        // Adding a new element should return true
        assertTrue("First add of 'alpha' should return true", set.add("alpha"));
        // Adding the same element again should return false
        assertFalse("Second add of 'alpha' should return false", set.add("alpha"));
        // Size should reflect only one unique element
        assertEquals("Set size should be 1 after duplicate add", 1, set.size());
        // The element should be present
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));

        // Adding a different element should succeed
        assertTrue("Add of a new element 'beta' should return true", set.add("beta"));
        assertEquals("Set size should be 2 after adding 'beta'", 2, set.size());
        assertTrue("Set should contain 'beta'", set.contains("beta"));

        // Test handling of null values (HashMap permits a single null key)
        assertTrue("First add of null should return true", set.add(null));
        assertFalse("Second add of null should return false", set.add(null));
        assertEquals("Set size should be 3 after adding null", 3, set.size());
        assertTrue("Set should contain null", set.contains(null));
    }
}
