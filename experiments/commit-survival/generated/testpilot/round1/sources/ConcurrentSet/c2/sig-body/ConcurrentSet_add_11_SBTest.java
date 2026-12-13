package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_add_11_SBTest {

    @Test
    public void testAdd() {
        // Create a new ConcurrentSet instance
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Adding a new element should return true
        assertTrue("First addition of 'alpha' should return true", set.add("alpha"));
        // The set should now contain the element
        assertTrue("Set should contain 'alpha' after addition", set.contains("alpha"));

        // Adding the same element again should return false (no duplicate)
        assertFalse("Second addition of 'alpha' should return false", set.add("alpha"));
        // The size should still be 1
        assertEquals("Set size should remain 1 after duplicate add", 1, set.size());

        // Adding a different element should succeed
        assertTrue("Adding a new element 'beta' should return true", set.add("beta"));
        assertTrue("Set should contain 'beta' after addition", set.contains("beta"));
        assertEquals("Set size should be 2 after adding two distinct elements", 2, set.size());

        // Test adding null (ConcurrentSet permits null values)
        assertTrue("First addition of null should return true", set.add(null));
        assertTrue("Set should contain null after addition", set.contains(null));
        assertFalse("Second addition of null should return false", set.add(null));
        assertEquals("Set size should be 3 after adding null", 3, set.size());
    }
}
