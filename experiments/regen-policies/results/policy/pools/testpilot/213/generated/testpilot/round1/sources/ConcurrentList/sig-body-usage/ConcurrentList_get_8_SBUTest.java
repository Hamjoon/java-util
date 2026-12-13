package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_get_8_SBUTest {

    @Test
    public void testGet() {
        // Create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Verify that get returns the correct elements
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));

        // Verify that accessing an index equal to size throws IndexOutOfBoundsException
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // Verify that accessing a negative index throws IndexOutOfBoundsException
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // Verify that after removing an element, get reflects the new ordering
        list.remove(1); // removes "second"
        assertEquals("first", list.get(0));
        assertEquals("third", list.get(1));
        assertEquals(2, list.size());
    }
}
