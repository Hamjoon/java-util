package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentSet_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Initially the size should be zero
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add three distinct elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals("Set should contain three distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        set.add("alpha");
        assertEquals("Adding a duplicate should not increase size", 3, set.size());

        // Remove one element and verify the size decreases
        set.remove("beta");
        assertEquals("After removal size should be 2", 2, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("After clear size should be 0", 0, set.size());

        // Verify size via Hamcrest matcher as an additional style check
        set.add("delta");
        set.add("epsilon");
        assertThat("Hamcrest matcher should confirm size 2", set.size(), Matchers.is(2));
    }
}
