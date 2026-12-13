package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#clear()}.
 */
public class ConcurrentList_clear_23_SUTest {

    @Test
    public void testClear() {
        // Create a list and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        List<Integer> initial = Arrays.asList(1, 2, 3, 4, 5);
        list.addAll(initial);

        // Verify initial state
        assertEquals("Pre‑clear size should match", initial.size(), list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());
        assertTrue("List should contain element 3 before clear", list.contains(3));

        // Perform clear
        list.clear();

        // Verify post‑clear state
        assertEquals("Size after clear should be 0", 0, list.size());
        assertTrue("List should be empty after clear", list.isEmpty());
        assertFalse("List should not contain any former element after clear", list.contains(1));

        // Accessing any index should now throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when accessing element after clear");
        } catch (IndexOutOfBoundsException expected) {
            // expected path
        }

        // Clear an already empty list – should remain empty and not throw
        list.clear();
        assertEquals("Size should remain 0 after clearing an already empty list", 0, list.size());
        assertTrue("List should still be empty after second clear", list.isEmpty());

        // Ensure the list can be reused after clear
        list.add(42);
        assertEquals("Size should be 1 after adding post‑clear", 1, list.size());
        assertEquals("Element added after clear should be retrievable", Integer.valueOf(42), list.get(0));
    }
}
