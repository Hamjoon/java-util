package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ConcurrentSet_add_11_STest {

    @Test
    public void testAdd() {
        // Create a fresh ConcurrentSet instance
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Adding a new element should return true
        assertTrue("First insertion of 'alpha' should succeed", set.add("alpha"));

        // Adding the same element again should return false (no duplicate)
        assertFalse("Second insertion of 'alpha' should be rejected", set.add("alpha"));

        // The set must contain the element that was added
        assertTrue("Set should contain 'alpha' after successful add", set.contains("alpha"));

        // Adding a different element should succeed
        assertTrue("Insertion of a distinct element 'beta' should succeed", set.add("beta"));

        // Verify both elements are present
        assertTrue("Set should contain both 'alpha' and 'beta'",
                set.containsAll(Arrays.asList("alpha", "beta")));
    }
}
