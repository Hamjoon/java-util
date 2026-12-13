package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_add_11_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh ConcurrentSet instance
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Adding a new element should succeed and return true
        assertTrue("First addition of 'alpha' should return true", set.add("alpha"));
        // The element must now be present in the set
        assertTrue("Set should contain 'alpha' after addition", set.contains("alpha"));

        // Adding the same element again should fail and return false
        assertFalse("Second addition of the same element should return false", set.add("alpha"));
        // The set should still contain only one instance of the element
        assertTrue("Set should still contain 'alpha' after duplicate add", set.contains("alpha"));

        // Adding a different element should also succeed
        assertTrue("Adding a distinct element 'beta' should return true", set.add("beta"));
        assertTrue("Set should contain 'beta' after addition", set.contains("beta"));

        // Verify the size reflects the number of unique elements added
        assertEquals("Set size should be 2 after adding two distinct elements", 2, set.size());
    }
}
