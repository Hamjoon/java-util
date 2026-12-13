package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@link ConcurrentList#addAll(int, java.util.Collection)} method.
 */
public class ConcurrentList_addAll_16_SUTest {

    @Test
    public void testAddAll() {
        // Create a list with initial elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Insert a collection in the middle of the list
        List<String> middle = Arrays.asList("x", "y");
        boolean changed = list.addAll(1, middle);
        assertTrue("addAll should report a change when elements are inserted", changed);
        assertEquals("List size after middle insertion", 5, list.size());
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("y", list.get(2));
        assertEquals("b", list.get(3));
        assertEquals("c", list.get(4));

        // Append a collection at the end of the list
        changed = list.addAll(list.size(), Collections.singleton("z"));
        assertTrue("addAll should report a change when appending", changed);
        assertEquals("List size after appending", 6, list.size());
        assertEquals("z", list.get(5));

        // Adding an empty collection should not modify the list and return false
        changed = list.addAll(2, Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", changed);
        assertEquals("List size should remain unchanged after adding empty collection", 6, list.size());

        // Null collection should throw NullPointerException
        try {
            list.addAll(0, null);
            fail("addAll should throw NullPointerException when the collection argument is null");
        } catch (NullPointerException expected) {
            // expected behavior
        }

        // Invalid index should throw IndexOutOfBoundsException
        try {
            list.addAll(-1, Collections.singleton("bad"));
            fail("addAll should throw IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected behavior
        }

        try {
            list.addAll(list.size() + 1, Collections.singleton("bad"));
            fail("addAll should throw IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException expected) {
            // expected behavior
        }
    }
}
