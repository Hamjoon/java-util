package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactSet_isEmpty_3_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactSet
        CompactSet<Integer> set = new CompactSet<>();

        // Initially the set should be empty
        assertTrue("Newly created set must be empty", set.isEmpty());
        assertThat(set.isEmpty(), Matchers.is(true));

        // Add an element and verify it is no longer empty
        set.add(42);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());
        assertThat(set.isEmpty(), Matchers.is(false));

        // Remove the element and verify the set becomes empty again
        set.remove(42);
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add multiple elements, clear the set and verify emptiness
        set.addAll(java.util.Arrays.asList(1, 2, 3));
        assertFalse("Set should not be empty after bulk add", set.isEmpty());
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
