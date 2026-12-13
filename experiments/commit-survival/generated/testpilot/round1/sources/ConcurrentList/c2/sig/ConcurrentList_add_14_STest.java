package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_14_STest {

    @Test
    public void testAdd() {
        // Arrange: create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Pre‑condition: the list should be empty
        assertTrue("List should be empty before adding", list.isEmpty());
        assertEquals("Initial size should be 0", 0, list.size());

        // Act: add an element
        boolean added = list.add("first-element");

        // Assert: add should return true
        assertTrue("add(E) should return true when element is added", added);

        // The list size must have increased by one
        assertEquals("Size should be 1 after adding one element", 1, list.size());

        // The element should be retrievable at index 0
        assertEquals("The element at index 0 should be the one that was added",
                     "first-element", list.get(0));

        // Adding a second element should also work
        boolean secondAdded = list.add("second-element");
        assertTrue(secondAdded);
        assertEquals(2, list.size());
        assertEquals("second-element", list.get(1));
    }
}
