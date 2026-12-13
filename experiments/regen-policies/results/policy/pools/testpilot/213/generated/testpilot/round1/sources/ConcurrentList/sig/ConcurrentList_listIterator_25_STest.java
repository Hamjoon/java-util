package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class ConcurrentList_listIterator_25_STest {

    @Test
    public void testListIterator() {
        // Prepare a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(4);

        // Obtain an iterator starting at index 2 (element value 3)
        ListIterator<Integer> it = list.listIterator(2);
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
        ListIterator<Integer> itStart = list.listIterator(0);
        assertFalse("Iterator at start should not have previous", itStart.hasPrevious());
        assertTrue("Iterator at start should have next", itStart.hasNext());

        // Iterator positioned after the last element
        ListIterator<Integer> itEnd = list.listIterator(list.size());
        assertFalse("Iterator at end should not have next", itEnd.hasNext());
        assertTrue("Iterator at end should have previous", itEnd.hasPrevious());

        // Verify that illegal indices throw IndexOutOfBoundsException
        try {
            list.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            list.listIterator(list.size() + 1);
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
