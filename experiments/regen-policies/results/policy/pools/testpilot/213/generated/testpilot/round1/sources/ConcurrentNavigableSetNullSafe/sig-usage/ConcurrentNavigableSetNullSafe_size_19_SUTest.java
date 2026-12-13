package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#size()}.
 */
public class ConcurrentNavigableSetNullSafe_size_19_SUTest {

    @Test
    public void testSize() {
        // Empty set should report size 0
        ConcurrentNavigableSetNullSafe<String> emptySet = new ConcurrentNavigableSetNullSafe<>();
        assertThat("Size of a newly created set should be 0", emptySet.size(), Matchers.is(0));

        // Populate a set and verify size reflects the number of distinct elements added
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));

        // Adding a duplicate element must not increase the size
        assertFalse(set.add(2));

        assertThat("Size should equal the number of unique elements added", set.size(), Matchers.is(3));

        // Remove an element and verify size decreases
        assertTrue(set.remove(1));
        assertThat("Size should decrease after removal", set.size(), Matchers.is(2));

        // Clear the set and verify size returns to 0
        set.clear();
        assertThat("Size after clear() should be 0", set.size(), Matchers.is(0));
    }
}
