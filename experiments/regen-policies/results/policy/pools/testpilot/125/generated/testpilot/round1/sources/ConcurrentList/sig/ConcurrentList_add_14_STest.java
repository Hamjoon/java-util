package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_14_STest {

    @Test
    public void testAdd() {
        // Arrange: create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Act: add a single element
        boolean added = list.add("first-element");

        // Assert: add should return true
        assertTrue("add(E) should return true when the element is added", added);
        // The list size must be 1
        assertEquals("List size should be 1 after one successful add", 1, list.size());
        // The element at index 0 must be the one we added
        assertEquals("The element stored at index 0 must match the added element",
                     "first-element", list.get(0));

        // Act: add a second element
        boolean addedSecond = list.add("second-element");

        // Assert: second add also returns true and size increments
        assertTrue("Second add should also return true", addedSecond);
        assertEquals("List size should be 2 after two adds", 2, list.size());
        assertEquals("Element at index 1 must be the second added element",
                     "second-element", list.get(1));
    }
}
