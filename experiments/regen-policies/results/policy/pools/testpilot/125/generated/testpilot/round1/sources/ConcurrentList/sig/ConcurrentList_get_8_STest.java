package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_get_8_STest {

    @Test
    public void testGet() {
        // Create a ConcurrentList and populate it with known values
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add(null); // also test that null values are handled

        // Verify that get returns the correct element for each valid index
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));
        assertEquals("gamma", list.get(2));
        assertNull(list.get(3));

        // Verify that the size matches the number of added elements
        assertEquals(4, list.size());

        // Verify that requesting an index equal to size throws IndexOutOfBoundsException
        try {
            list.get(4);
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException expected) {
            // expected path
        }

        // Verify that requesting a negative index throws IndexOutOfBoundsException
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected path
        }

        // Verify that after removing an element, get reflects the new ordering
        list.remove(1); // removes "beta"
        assertEquals(3, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));
        assertNull(list.get(2));
    }
}
