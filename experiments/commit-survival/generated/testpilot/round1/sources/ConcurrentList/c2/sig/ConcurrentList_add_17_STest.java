package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_STest {

    @Test
    public void testAdd() {
        // Create a list and populate it with two elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("c");

        // Insert an element at index 1 and verify the list is correctly shifted
        list.add(1, "b");
        assertEquals("List size should be 3 after insertion", 3, list.size());
        assertEquals("Element at index 0 should be 'a'", "a", list.get(0));
        assertEquals("Element at index 1 should be the newly inserted 'b'", "b", list.get(1));
        assertEquals("Element at index 2 should be the original 'c'", "c", list.get(2));

        // Verify that inserting at an index greater than size throws IndexOutOfBoundsException
        try {
            list.add(5, "d");
            fail("Expected IndexOutOfBoundsException when adding at index 5 (size is 3)");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }

        // Verify that inserting at a negative index also throws IndexOutOfBoundsException
        try {
            list.add(-1, "e");
            fail("Expected IndexOutOfBoundsException when adding at a negative index");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
