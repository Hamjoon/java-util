package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_STest {

    @Test
    public void testContains() {
        // Create a fresh ConcurrentSet and populate it with a few distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());

        // Add elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Verify that the set reports the presence of each added element
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Verify that a non‑present element is correctly reported as absent
        assertFalse("Set should not contain 'delta'", set.contains("delta"));

        // Adding a duplicate should not change the result of contains()
        set.add("alpha");
        assertTrue("Set should still contain 'alpha' after duplicate add", set.contains("alpha"));

        // Verify that contains works with an equal but distinct object instance
        String anotherAlpha = new String("alpha");
        assertTrue("Set should contain an equal string instance", set.contains(anotherAlpha));

        // Remove an element and ensure contains reflects the removal
        set.remove("beta");
        assertFalse("Set should no longer contain 'beta' after removal", set.contains("beta"));
    }
}
