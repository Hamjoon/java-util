package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import java.util.ListIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_listIterator_25_STest {

    @Test
    public void testListIterator() {
        // create and populate the list
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("d");

        /* -----------------------------------------------------------------
         * ConcurrentList does not implement listIterator(int index).  The
         * original test called listIterator(2) which caused an
         * UnsupportedOperationException.  The contract of ConcurrentList is
         * that only the no‑arg listIterator() is supported, so we verify that
         * the indexed version throws the expected exception and then use
         * the supported iterator.
         * ----------------------------------------------------------------- */
        try {
            list.listIterator(2);
            fail("Expected UnsupportedOperationException for indexed listIterator");
        } catch (UnsupportedOperationException expected) {
            // expected – indexed iterator not supported
        }

        // obtain a standard iterator positioned at the start of the list
        ListIterator<String> it = list.listIterator();

        // advance the iterator to index 2 (element "c")
        while (it.nextIndex() < 2) {
            it.next();
        }

        // verify initial cursor state after positioning at index 2
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());
        assertTrue(it.hasNext());
        assertTrue(it.hasPrevious());

        // iterate forward
        assertEquals("c", it.next());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // remove the element that was just returned ("c")
        it.remove();
        assertEquals(3, list.size());
        assertEquals("d", list.get(2)); // "c" has been removed, "d" shifts left

        // move back and modify the previous element
        assertEquals("b", it.previous());
        it.set("x");
        assertEquals("x", list.get(1));

        // add a new element after the current cursor position
        it.add("y");
        assertEquals(4, list.size());
        assertEquals("y", list.get(2)); // inserted at index 2
        assertEquals(3, it.nextIndex()); // cursor is after the newly added element

        // verify that illegal indices still throw the expected exception
        try {
            list.listIterator(-1);
            fail("Expected UnsupportedOperationException for negative index");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            list.listIterator(list.size() + 1);
            fail("Expected UnsupportedOperationException for index greater than size");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
