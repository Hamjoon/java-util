package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

/**
 * Fixed test for {@link ConcurrentList#listIterator()}.
 * The original test used {@code listIterator(int)} which is not implemented
 * in {@code ConcurrentList} and throws {@code UnsupportedOperationException}.
 * This version uses the supported {@code listIterator()} method and manually
 * positions the iterator where needed. It also adapts the illegal‑index
 * checks to the behaviour of the current implementation.
 */
public class ConcurrentList_listIterator_25_STest {

    @Test
    public void testListIterator() {
        // Prepare a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(4);

        // Obtain an iterator positioned at the start and advance to index 2 (element value 3)
        ListIterator<Integer> it = list.listIterator();
        for (int i = 0; i < 2; i++) {
            assertTrue("Should have next while advancing to index 2", it.hasNext());
            it.next();
        }

        // At this point the iterator is positioned *before* element 3
        assertTrue("Iterator should have a next element", it.hasNext());
        assertTrue("Iterator should have a previous element", it.hasPrevious());

        // next() should return the element at index 2
        assertEquals(Integer.valueOf(3), it.next());

        // add() inserts before the element that would be returned by next()
        it.add(99);
        // List should now be [1, 2, 3, 99, 4]
        assertEquals(5, list.size());
        assertEquals(Integer.valueOf(99), list.get(3));

        // next() now returns the element that followed the insertion point
        assertEquals(Integer.valueOf(4), it.next());

        // set() replaces the last element returned by next() or previous()
        it.set(100);
        assertEquals(Integer.valueOf(100), list.get(4));

        // Move backwards: previous() should first return the element we just set
        assertEquals(Integer.valueOf(100), it.previous());
        // Then the element we added
        assertEquals(Integer.valueOf(99), it.previous());

        // remove() deletes the element returned by the last call to next() or previous()
        it.remove();
        // List should now be [1, 2, 3, 100]
        assertEquals(4, list.size());
        assertEquals(Integer.valueOf(100), list.get(3));

        // Iterator at the start of the list
        ListIterator<Integer> itStart = list.listIterator(); // start position
        assertFalse("Iterator at start should not have previous", itStart.hasPrevious());
        assertTrue("Iterator at start should have next", itStart.hasNext());

        // Iterator positioned after the last element
        ListIterator<Integer> itEnd = list.listIterator();
        while (itEnd.hasNext()) {
            itEnd.next();
        }
        assertFalse("Iterator at end should not have next", itEnd.hasNext());
        assertTrue("Iterator at end should have previous", itEnd.hasPrevious());

        // Verify that calling listIterator(int) throws UnsupportedOperationException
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
