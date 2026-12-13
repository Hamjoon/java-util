package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;

public class ConcurrentList_listIterator_24_SUTest {

    @Test
    public void testListIterator() {
        // Prepare a list with a known snapshot
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("A");
        list.add("B");
        list.add("C");

        // Obtain a list iterator – it should reflect a snapshot of the list at this moment
        ListIterator<String> it = list.listIterator();

        // Verify initial cursor state
        assertTrue(it.hasNext());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // Forward iteration over the snapshot
        assertEquals("A", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        assertEquals("B", it.next());
        assertEquals("C", it.next());

        // After the last element
        assertFalse(it.hasNext());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // Backward iteration
        assertTrue(it.hasPrevious());
        assertEquals("C", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // The iterator must be read‑only – all mutating operations should throw
        try {
            it.remove();
            fail("Expected UnsupportedOperationException on remove()");
        } catch (UnsupportedOperationException ignored) { }

        try {
            it.set("X");
            fail("Expected UnsupportedOperationException on set()");
        } catch (UnsupportedOperationException ignored) { }

        try {
            it.add("Y");
            fail("Expected UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException ignored) { }

        // Modify the underlying list after the iterator was created.
        // The iterator must continue to see the original snapshot (no "D").
        list.add("D");
        assertFalse(it.hasNext());               // still thinks we are at the end of the original snapshot
        assertEquals("C", it.previous());        // can still walk backwards over original elements
        assertEquals("B", it.previous());
        assertEquals("A", it.previous());
        assertFalse(it.hasPrevious());

        // Verify proper exception when moving before the start of the snapshot
        try {
            it.previous();
            fail("Expected NoSuchElementException when calling previous() at start");
        } catch (NoSuchElementException ignored) { }
    }
}
