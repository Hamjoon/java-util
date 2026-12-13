package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.ConcurrentSet
// public int size()
public class ConcurrentSet_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentSet and verify its initial size
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a single element and verify size increments
        set.add("alpha");
        assertEquals("Size should be 1 after adding one element", 1, set.size());

        // Add multiple distinct elements
        set.add("beta");
        set.add("gamma");
        assertEquals("Size should be 3 after adding three distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        set.add("alpha");
        assertEquals("Size should remain 3 when adding a duplicate", 3, set.size());

        // Remove an element and verify size decrements
        set.remove("beta");
        assertEquals("Size should be 2 after removing one element", 2, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("Size should be 0 after clear()", 0, set.size());
    }
}
