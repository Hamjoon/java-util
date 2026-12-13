package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_14_SBTest {

    @Test
    public void testAdd() {
        // Arrange: create a fresh ConcurrentList instance
        ConcurrentList<String> list = new ConcurrentList<>();

        // Act: add an element
        boolean added = list.add("element");

        // Assert: the add operation reports success
        assertTrue("add() should return true when the element is added", added);
        // The list should now contain exactly one element, the one we added
        assertEquals("List size should be 1 after a single add", 1, list.size());
        assertEquals("The element at index 0 should be the one that was added",
                     "element", list.get(0));
    }
}
