package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentList#isEmpty()}.
 */
public class ConcurrentList_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty ConcurrentList
        ConcurrentList<Integer> list = new ConcurrentList<>();

        // The list should report as empty initially
        assertTrue("New list should be empty", list.isEmpty());
        assertThat("Hamcrest check for empty", list.isEmpty(), Matchers.is(true));

        // Add an element and verify the list is no longer empty
        list.add(42);
        assertFalse("List with one element should not be empty", list.isEmpty());
        assertThat("Hamcrest check for non‑empty", list.isEmpty(), Matchers.is(false));

        // Remove the element and verify the list becomes empty again
        list.remove(0);
        assertTrue("List should be empty after removing the element", list.isEmpty());
        assertThat("Hamcrest final check for empty", list.isEmpty(), Matchers.is(true));
    }
}
