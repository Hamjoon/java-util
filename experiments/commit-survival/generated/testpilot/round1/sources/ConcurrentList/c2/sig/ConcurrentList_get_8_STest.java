package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_get_8_STest {

    @Test
    public void testGet() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // 1. Verify that calling get on an empty list throws IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when getting from an empty list");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // 2. Populate the list with known values
        list.add("first");
        list.add("second");
        list.add("third");

        // 3. Verify that get returns the correct elements for valid indices
        assertEquals("first",  list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third",  list.get(2));

        // 4. Remove the element at index 1 and verify the list shifts correctly
        list.remove(1);
        assertEquals("first", list.get(0));
        assertEquals("third", list.get(1));

        // 5. Verify that a negative index throws IndexOutOfBoundsException
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // 6. Verify that an index beyond the current size throws IndexOutOfBoundsException
        try {
            list.get(5);
            fail("Expected IndexOutOfBoundsException for out‑of‑range index");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
