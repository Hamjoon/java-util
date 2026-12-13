package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create a new ConcurrentList; it should be empty initially.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue("New list must be empty", list.isEmpty());

        // Add an element and verify that the list is no longer empty.
        list.add(42);
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Remove the element and verify that the list becomes empty again.
        list.remove(Integer.valueOf(42));
        assertTrue("List should be empty after removing the only element", list.isEmpty());
    }
}
