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

        // Obtain a list iterator starting at the beginning and advance to index 2 (element "C")
        ListIterator<String> it = list.listIterator();   // starts at index 0
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // advance two positions (A, B) so that the cursor is before "C"
        it.next(); // "A"
        it.next(); // "B"

        // Verify iterator state after positioning at index 2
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
        ListIterator<String> snapshotIt = list.listIterator(); // snapshot at current state (4 elements)
        list.add("E"); // modify the underlying list after iterator creation

        // The snapshot iterator should still see only the original 4 elements
        assertEquals("A", snapshotIt.next());
        assertEquals("B", snapshotIt.next());
        assertEquals("C", snapshotIt.next());
        assertEquals("D", snapshotIt.next());
        assertFalse(snapshotIt.hasNext());

        // Index bounds checking – ConcurrentList does not support indexed listIterator,
        // so we verify that calling it with an index throws UnsupportedOperationException.
        try {
            list.listIterator(-1);
            fail("Expected UnsupportedOperationException for negative index");
        } catch (UnsupportedOperationException | IndexOutOfBoundsException ignored) {
            // either exception is acceptable given the current implementation
        }

        try {
            list.listIterator(list.size() + 1);
            fail("Expected UnsupportedOperationException for index > size");
        } catch (UnsupportedOperationException | IndexOutOfBoundsException ignored) {
            // either exception is acceptable
        }

        // Iterator positioned at the end after the list has grown to include "E"
        ListIterator<String> endIt = list.listIterator(); // create after "E" was added
        while (endIt.hasNext()) {
            endIt.next(); // advance to the end
        }
        assertFalse(endIt.hasNext());
        assertTrue(endIt.hasPrevious());
        assertEquals("E", endIt.previous()); // the element added after snapshot creation
    }
}
