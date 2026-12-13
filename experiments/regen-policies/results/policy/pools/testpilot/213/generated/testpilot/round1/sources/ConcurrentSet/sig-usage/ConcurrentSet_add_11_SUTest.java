package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_add_11_SUTest {

    @Test
    public void testAdd() {
        // Create a fresh set
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Adding a new element should return true and make it present
        assertTrue("First insertion should succeed", set.add("first"));
        assertTrue("Set should contain the newly added element", set.contains("first"));

        // Adding the same element again should return false (no change)
        assertFalse("Duplicate insertion should be reported as false", set.add("first"));
        assertTrue("Set should still contain the element after duplicate add", set.contains("first"));

        // Adding null should be allowed and reported as true the first time
        assertTrue("First null insertion should succeed", set.add(null));
        assertTrue("Set should contain null after insertion", set.contains(null));

        // Adding null a second time should return false
        assertFalse("Duplicate null insertion should be reported as false", set.add(null));
        assertTrue("Set should still contain null after duplicate add", set.contains(null));

        // Add a few more distinct elements
        assertTrue(set.add("second"));
        assertTrue(set.add("third"));

        // Verify total distinct elements (including null) are 4
        int count = 0;
        for (String s : set) {
            count++;
        }
        assertEquals("Set should contain exactly four distinct elements", 4, count);
    }
}
