package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompactSet_contains_3_STest {

    @Test
    public void testContains() {
        // Create a CompactSet and populate it with a few values
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());

        // Add elements
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals("Set size should be 3 after adding three distinct elements", 3, set.size());

        // Positive contains checks
        assertTrue("Set must contain element 2", set.contains(2));
        assertTrue("Set must contain element 1", set.contains(1));
        assertTrue("Set must contain element 3", set.contains(3));

        // Negative contains checks
        assertFalse("Set must not contain element 4", set.contains(4));
        assertFalse("Set must not contain a different type (String)", set.contains("2"));

        // Null handling – CompactSet supports null elements
        set.add(null);
        assertTrue("Set must contain null after it has been added", set.contains(null));

        // Remove an element and verify it is no longer contained
        set.remove(2);
        assertFalse("Set must not contain element 2 after removal", set.contains(2));
        assertEquals("Set size should be 3 after removing one element (null still present)", 3, set.size());

        // Verify that contains works with the remaining elements
        assertThat(set, hasItem(1));
        assertThat(set, hasItem(3));
        // Use nullValue() matcher for null because hasItem(null) leads to NPE
        assertThat(set, hasItem(nullValue()));
    }
}
