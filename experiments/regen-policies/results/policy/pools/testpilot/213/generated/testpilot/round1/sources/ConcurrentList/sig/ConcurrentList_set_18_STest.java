package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_set_18_STest {

    @Test
    public void testSet() {
        // Create a list with known contents
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("bravo");
        list.add("charlie");

        // Replace the element at index 1 and verify the returned old value
        String oldValue = list.set(1, "zulu");
        assertEquals("bravo", oldValue);
        // Verify the new value is now stored at the same index
        assertEquals("zulu", list.get(1));
        // Size must remain unchanged
        assertEquals(3, list.size());

        // Verify that setting an element beyond the current size throws IndexOutOfBoundsException
        try {
            list.set(5, "out-of-bounds");
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Verify that setting an element at a negative index also throws IndexOutOfBoundsException
        try {
            list.set(-1, "negative");
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Verify that setting a null element works (if the list permits nulls)
        String previous = list.set(0, null);
        assertEquals("alpha", previous);
        assertNull(list.get(0));
    }
}
