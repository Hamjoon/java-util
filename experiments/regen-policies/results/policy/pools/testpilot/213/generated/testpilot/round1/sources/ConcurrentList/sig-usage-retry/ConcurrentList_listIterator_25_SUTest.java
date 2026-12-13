package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.Arrays;

public class ConcurrentList_listIterator_25_SUTest {

    @Test
    public void testListIterator() {
        // Prepare a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("A", "B", "C"));

        // Obtain a list iterator starting at the beginning
        ListIterator<String> it = list.listIterator();

        // Advance the iterator so that the cursor is positioned at index 1 (element "B")
        assertTrue(it.hasNext());
        assertEquals("A", it.next()); // cursor now points to index 1 (before "B")

        // The iterator should have a previous element ("A")
        assertTrue(it.hasPrevious());
        assertEquals("A", it.previous());
        // After moving back, nextIndex should be 0
        assertEquals(0, it.nextIndex());

        // Move forward again to the original position (cursor at index 1)
        assertTrue(it.hasNext());
        assertEquals("A", it.next()); // back to index 1

        // Iterate forward through the remaining elements
        assertEquals("B", it.next());
        assertEquals("C", it.next());
        assertFalse(it.hasNext());

        // Snapshot semantics: modifications after iterator creation are not visible
        list.add("D");
        assertFalse(it.hasNext()); // still false, iterator does not see "D"

        // Verify that the index‑based listIterator is not supported (as per current implementation)
        try {
            list.listIterator(-1);
            fail("Expected UnsupportedOperationException for negative index");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            list.listIterator(list.size() + 1);
            fail("Expected UnsupportedOperationException for index greater than size");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
