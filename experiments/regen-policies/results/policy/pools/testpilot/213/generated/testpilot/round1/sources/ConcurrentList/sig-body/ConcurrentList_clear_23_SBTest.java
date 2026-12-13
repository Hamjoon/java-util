package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConcurrentList#clear()}.
 */
public class ConcurrentList_clear_23_SBTest {

    @Test
    public void testClear() {
        // Create a new ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Verify initial state
        assertEquals("List should contain three elements before clear", 3, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());

        // Clear the list
        list.clear();

        // Verify that the list is empty after clear
        assertEquals("List should be empty after clear", 0, list.size());
        assertTrue("List should report empty after clear", list.isEmpty());

        // Clear an already empty list – should remain empty and not throw
        list.clear();
        assertEquals("Clearing an already empty list should keep size at 0", 0, list.size());

        // Ensure the list can be reused after clear
        list.add(4);
        assertEquals("List should contain one element after adding post‑clear", 1, list.size());
        assertEquals("The element added after clear should be retrievable", Integer.valueOf(4), list.get(0));
    }
}
