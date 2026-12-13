package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

/**
 * Tests the snapshot behavior of {@link ConcurrentList#listIterator()}.
 */
public class ConcurrentList_listIterator_24_SBTest {

    @Test
    public void testListIterator() {
        // Create a ConcurrentList and populate it.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Obtain a snapshot iterator.
        ListIterator<Integer> it = list.listIterator();

        // The iterator should start at the beginning.
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(0, it.previousIndex()); // after first next(), previousIndex is 0
        assertEquals(1, it.nextIndex());     // nextIndex points to element 2

        // Modify the original list after the iterator was created.
        list.add(4); // this must NOT be visible through the iterator.

        // Continue iterating forward.
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(2), it.next());
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());

        // The newly added element (4) must not appear.
        assertFalse(it.hasNext());

        // Test backward iteration.
        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(3), it.previous());
        assertEquals(Integer.valueOf(2), it.previous());
        assertEquals(Integer.valueOf(1), it.previous());
        assertFalse(it.hasPrevious());

        // Verify that calling remove on the snapshot iterator does NOT affect the original list.
        // Reset iterator to the start.
        it = list.listIterator();
        assertEquals(Integer.valueOf(1), it.next());
        it.remove(); // removes from the *snapshot* ArrayList, not from ConcurrentList

        // The ConcurrentList must still contain all four elements (1,2,3,4).
        assertEquals(4, list.size());
        assertTrue(list.contains(1));
        assertTrue(list.contains(2));
        assertTrue(list.contains(3));
        assertTrue(list.contains(4));
    }
}
