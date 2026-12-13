package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class ConcurrentList_listIterator_24_SUTest {

    @Test
    public void testListIterator() {
        // Arrange: create a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("A");
        list.add("B");
        list.add("C");

        // Act: obtain a list iterator (snapshot view) and then mutate the original list
        ListIterator<String> it = list.listIterator();
        list.add("D"); // mutation after iterator creation must not affect the iterator

        // Assert: iterator reflects the original snapshot only
        assertTrue(it.hasNext());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // forward iteration
        assertEquals("A", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        assertEquals("B", it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        assertEquals("C", it.next());
        assertFalse(it.hasNext());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // backward iteration using previous()
        assertTrue(it.hasPrevious());
        assertEquals("C", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        assertEquals("B", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        assertEquals("A", it.previous());
        assertFalse(it.hasPrevious());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // The iterator must be read‑only; remove() should throw UnsupportedOperationException
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // set() and add() are also unsupported for a read‑only iterator
        try {
            it.set("X");
            fail("Expected UnsupportedOperationException from iterator.set()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("Y");
            fail("Expected UnsupportedOperationException from iterator.add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
