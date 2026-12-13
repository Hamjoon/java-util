package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#clear()}.
 */
public class ConcurrentNavigableSetNullSafe_clear_24_SUTest {

    @Test
    public void testClear() {
        // Create a new set and verify it starts empty
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Populate the set with a few elements
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        assertFalse("Set should not be empty after adding elements", set.isEmpty());
        assertEquals("Size should reflect number of added elements", 5, set.size());
        assertTrue("Set should contain element 3", set.contains(3));

        // Clear the set
        set.clear();

        // Verify that the set is now empty and size is zero
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());

        // Verify that previously present elements are no longer contained
        assertFalse("Set should not contain element 3 after clear()", set.contains(3));

        // Calling clear on an already empty set should not throw and remain empty
        set.clear();
        assertTrue("Set should remain empty after second clear()", set.isEmpty());
        assertEquals("Size should remain 0 after second clear()", 0, set.size());

        // Additional sanity check using Hamcrest matchers
        assertThat("Set should be empty (hamcrest)", set, Matchers.emptyIterable());
    }
}
