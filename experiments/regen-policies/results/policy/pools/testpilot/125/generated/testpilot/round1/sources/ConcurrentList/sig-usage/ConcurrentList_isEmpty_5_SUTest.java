package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentList#isEmpty()}.
 */
public class ConcurrentList_isEmpty_5_SUTest {

    @Test
    public void testIsEmpty() {
        // A freshly created list must be empty.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue("New list should be empty", list.isEmpty());

        // Adding a single element makes it non‑empty.
        list.add(42);
        assertFalse("List after adding an element should not be empty", list.isEmpty());

        // Clearing the list returns it to the empty state.
        list.clear();
        assertTrue("List after clear() should be empty", list.isEmpty());

        // Bulk add makes the list non‑empty again.
        list.addAll(Arrays.asList(1, 2, 3));
        assertFalse("List after addAll() should not be empty", list.isEmpty());

        // Removing all added elements restores emptiness.
        list.removeAll(Arrays.asList(1, 2, 3));
        assertTrue("List after removeAll() should be empty", list.isEmpty());
    }
}
