package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code clear()} method of {@link ConcurrentList}.
 */
public class ConcurrentList_clear_23_STest {

    @Test
    public void testClear() {
        // Arrange: create a list and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Pre‑condition checks
        assertEquals("List should contain three elements before clear", 3, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());
        assertThat("List should contain the expected elements before clear",
                list, Matchers.contains(1, 2, 3));

        // Act: clear the list
        list.clear();

        // Assert: list is empty and size is zero
        assertEquals("List size should be zero after clear", 0, list.size());
        assertTrue("List should be empty after clear", list.isEmpty());
        assertThat("Iterator should have no elements after clear", list, Matchers.empty());

        // Act again: add a new element after clear
        list.add(4);

        // Assert: list behaves normally after being cleared
        assertEquals("List size should be one after adding a new element", 1, list.size());
        assertFalse("List should not be empty after adding a new element", list.isEmpty());
        assertThat("List should contain the newly added element", list, Matchers.contains(4));

        // Act: clear an already empty list (no exception should be thrown)
        list.clear();
        list.clear(); // second clear on empty list

        // Final assertions
        assertEquals("List size should remain zero after clearing an empty list", 0, list.size());
        assertTrue("List should still be empty after clearing an empty list", list.isEmpty());
    }
}
