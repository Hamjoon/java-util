package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class ConcurrentList_listIterator_25_SUTest {

    @Test
    public void testListIterator() {
        // Prepare a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("A");
        list.add("B");
        list.add("C");
        list.add("D");

        // Obtain a list iterator starting at index 2 (element "C")
        ListIterator<String> it = list.listIterator(2);

        // Verify iterator state at creation
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // Forward iteration
        assertTrue(it.hasNext());
        assertEquals("C", it.next());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        assertTrue(it.hasNext());
        assertEquals("D", it.next());
        assertFalse(it.hasNext());
        assertEquals(4, it.nextIndex()); // past the end
        assertEquals(3, it.previousIndex());

        // Backward iteration
        assertTrue(it.hasPrevious());
        assertEquals("D", it.previous());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        assertTrue(it.hasPrevious());
        assertEquals("C", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // The iterator should be read‑only
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("X");
            fail("Expected UnsupportedOperationException from set()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("Y");
            fail("Expected UnsupportedOperationException from add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Snapshot semantics: modifications after iterator creation must not affect it
        ListIterator<String> snapshotIt = list.listIterator(0);
        list.add("E"); // modify the underlying list after iterator creation
        // The snapshot iterator should still see only the original 4 elements
        assertEquals("A", snapshotIt.next());
        assertEquals("B", snapshotIt.next());
        assertEquals("C", snapshotIt.next());
        assertEquals("D", snapshotIt.next());
        assertFalse(snapshotIt.hasNext());

        // Index bounds checking
        try {
            list.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            list.listIterator(list.size() + 1);
            fail("Expected IndexOutOfBoundsException for index > size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // Index equal to size should give an iterator with no next elements
        ListIterator<String> endIt = list.listIterator(list.size());
        assertFalse(endIt.hasNext());
        assertTrue(endIt.hasPrevious());
        assertEquals("E", endIt.previous()); // the element added after snapshot creation
    }
}
