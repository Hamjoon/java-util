package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_add_4_SUTest {

    @Test
    public void testAdd() {
        // Create a new CompactSet instance
        CompactSet<String> set = new CompactSet<>();

        // Adding a new element should return true and increase the size
        assertTrue("First addition of \"alpha\" should return true", set.add("alpha"));
        assertEquals("Size should be 1 after adding one element", 1, set.size());

        // Adding the same element again should return false and not change the size
        assertFalse("Second addition of \"alpha\" should return false", set.add("alpha"));
        assertEquals("Size should remain 1 after duplicate addition", 1, set.size());

        // Adding a different element should succeed
        assertTrue("Adding a different element \"beta\" should return true", set.add("beta"));
        assertEquals("Size should be 2 after adding a second distinct element", 2, set.size());

        // Verify that both elements are present
        assertTrue("Set should contain \"alpha\"", set.contains("alpha"));
        assertTrue("Set should contain \"beta\"", set.contains("beta"));

        // Test handling of null values
        assertTrue("First addition of null should return true", set.add(null));
        assertEquals("Size should be 3 after adding null", 3, set.size());
        assertTrue("Set should contain null", set.contains(null));

        // Adding null again should return false and not change the size
        assertFalse("Second addition of null should return false", set.add(null));
        assertEquals("Size should remain 3 after duplicate null addition", 3, set.size());

        // Ensure iterator reflects the correct elements (order is not guaranteed)
        int count = 0;
        for (String s : set) {
            count++;
            // No exception should be thrown while iterating
        }
        assertEquals("Iterator should traverse exactly the number of elements in the set", set.size(), count);
    }
}
