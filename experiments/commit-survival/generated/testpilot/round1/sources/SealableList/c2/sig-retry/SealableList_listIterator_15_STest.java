package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

/**
 * Tests for {@link SealableList#listIterator(int)}.
 */
public class SealableList_listIterator_15_STest {

    @Test
    public void testListIterator() {
        // --------------------------------------------------------------------
        // 1. Normal iteration behaviour before the list is sealed
        // --------------------------------------------------------------------
        // SealableList is not generic in the version used for the tests, so we
        // work with the raw type and rely on autoboxing for the Integer values.
        SealableList list = new SealableList();
        list.add(Integer.valueOf(10));
        list.add(Integer.valueOf(20));
        list.add(Integer.valueOf(30));
        list.add(Integer.valueOf(40));

        // Obtain an iterator that starts at index 2 (i.e. before element 30)
        ListIterator it = list.listIterator(2);

        // The iterator should report the correct indices
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // next() should return the element at index 2
        assertEquals(Integer.valueOf(30), it.next());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // previous() should step back to the element we just visited
        assertEquals(Integer.valueOf(30), it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // The iterator must be able to traverse the whole list forward
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(20), it.previous()); // move back to 20
        assertEquals(Integer.valueOf(20), it.next());     // forward again
        assertEquals(Integer.valueOf(30), it.next());
        assertEquals(Integer.valueOf(40), it.next());
        assertFalse(it.hasNext());

        // --------------------------------------------------------------------
        // 2. Behaviour after the list is sealed – mutating operations must fail
        // --------------------------------------------------------------------
        list.seal(); // make the list immutable

        ListIterator sealedIt = list.listIterator(0);
        // read‑only operations still work
        assertTrue(sealedIt.hasNext());
        assertEquals(Integer.valueOf(10), sealedIt.next());

        // mutating operations must throw UnsupportedOperationException
        try {
            sealedIt.remove();
            fail("Expected UnsupportedOperationException on remove() after seal");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            sealedIt.set(Integer.valueOf(99));
            fail("Expected UnsupportedOperationException on set() after seal");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            sealedIt.add(Integer.valueOf(99));
            fail("Expected UnsupportedOperationException on add() after seal");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // --------------------------------------------------------------------
        // 3. Index bounds – illegal indices must throw IndexOutOfBoundsException
        // --------------------------------------------------------------------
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
    }
}
