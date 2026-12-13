package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import java.util.Iterator;
import static org.junit.Assert.*;

public class ConcurrentList_iterator_11_STest {

    @Test
    public void testIterator() {
        // Create a list and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Obtain an iterator – this should reflect the current state of the list
        Iterator<Integer> it = list.iterator();

        // The iterator must return the elements in insertion order
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());

        // Modify the underlying list after the iterator has been created.
        // The iterator must remain functional and must not throw a
        // ConcurrentModificationException.
        list.add(4);
        list.remove(Integer.valueOf(2));

        // Continue iterating – the iterator should still see the original
        // snapshot (i.e., 2 and 3) and must not see the newly added element 4.
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(2), it.next());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());

        // No more elements should be available from this iterator.
        assertFalse(it.hasNext());
    }
}
