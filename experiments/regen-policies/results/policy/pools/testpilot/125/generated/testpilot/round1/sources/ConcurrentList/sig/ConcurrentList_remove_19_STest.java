package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_remove_19_STest {

    @Test
    public void testRemove() {
        // Create a list and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Remove the element at index 1 (the middle element)
        String removedMiddle = list.remove(1);
        assertEquals("b", removedMiddle);
        assertThat(list, Matchers.contains("a", "c"));
        assertEquals(2, list.size());

        // Remove the first element (now at index 0)
        String removedFirst = list.remove(0);
        assertEquals("a", removedFirst);
        assertThat(list, Matchers.contains("c"));
        assertEquals(1, list.size());

        // Remove the last remaining element
        String removedLast = list.remove(0);
        assertEquals("c", removedLast);
        assertTrue(list.isEmpty());

        // Verify that removing from an empty list throws IndexOutOfBoundsException
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty list");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception
        }
    }
}
