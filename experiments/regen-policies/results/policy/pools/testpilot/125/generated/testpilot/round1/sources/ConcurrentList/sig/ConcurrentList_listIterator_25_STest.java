package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;

public class ConcurrentList_listIterator_25_STest {

    @Test
    public void testListIterator() {
        // Prepare a list with known ordering
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("d");

        // Obtain an iterator positioned at index 2 (just before element "c")
        ListIterator<String> it = list.listIterator(2);

        // Basic state checks
        assertTrue(it.hasPrevious());
        assertTrue(it.hasNext());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // Forward iteration
        assertEquals("c", it.next());               // moves to index 3
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // Backward iteration
        assertEquals("c", it.previous());           // back to index 2
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // Move to the end of the list
        assertEquals("c", it.next());               // index 3
        assertEquals("d", it.next());               // index 4 (end)
        assertFalse(it.hasNext());
        assertEquals(4, it.nextIndex());

        // next() at end must throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() at end of list");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Verify behavior of iterator at the very start of the list
        ListIterator<String> startIt = list.listIterator(0);
        assertFalse(startIt.hasPrevious());
        assertEquals(-1, startIt.previousIndex());

        // previous() at start must throw NoSuchElementException
        try {
            startIt.previous();
            fail("Expected NoSuchElementException when calling previous() at start of list");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
