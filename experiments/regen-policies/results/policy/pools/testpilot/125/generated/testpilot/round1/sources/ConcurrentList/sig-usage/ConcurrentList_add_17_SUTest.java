package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_SUTest {

    @Test
    public void testAdd() {
        // Create a list with a few initial elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("zero");
        list.add("one");
        list.add("two");

        // Insert an element in the middle
        list.add(1, "inserted");
        assertEquals("List size after middle insert", 4, list.size());
        assertEquals("zero", list.get(0));
        assertEquals("inserted", list.get(1));
        assertEquals("one", list.get(2));
        assertEquals("two", list.get(3));

        // Insert at the beginning
        list.add(0, "first");
        assertEquals("List size after prepend", 5, list.size());
        assertEquals("first", list.get(0));
        assertEquals("zero", list.get(1));

        // Insert at the end (index == size)
        list.add(list.size(), "last");
        assertEquals("List size after append", 6, list.size());
        assertEquals("last", list.get(list.size() - 1));

        // Insert a null element
        list.add(2, null);
        assertEquals("List size after inserting null", 7, list.size());
        assertNull("Element at index 2 should be null", list.get(2));

        // Verify that illegal indexes throw IndexOutOfBoundsException
        try {
            list.add(-1, "bad");
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        try {
            list.add(list.size() + 1, "bad");
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
