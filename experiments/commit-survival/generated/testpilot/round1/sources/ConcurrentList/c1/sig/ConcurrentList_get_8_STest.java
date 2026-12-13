package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_get_8_STest {

    @Test
    public void testGet() {
        // Create a list and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("zero");
        list.add("one");
        list.add("two");

        // Normal index access
        assertEquals("zero", list.get(0));
        assertEquals("one",  list.get(1));
        assertEquals("two",  list.get(2));

        // Remove an element and verify shifting
        list.remove(1); // removes "one"
        assertEquals("zero", list.get(0));
        assertEquals("two",  list.get(1));
        assertEquals(2, list.size());

        // Boundary checks – negative index
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Boundary checks – index equal to size
        try {
            list.get(list.size());
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Boundary checks – index greater than size
        try {
            list.get(100);
            fail("Expected IndexOutOfBoundsException for index far beyond size");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
