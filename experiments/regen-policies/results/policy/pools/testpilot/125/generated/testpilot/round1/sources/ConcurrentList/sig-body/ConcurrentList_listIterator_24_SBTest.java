package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class ConcurrentList_listIterator_24_SBTest {

    @Test
    public void testListIterator() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Obtain a snapshot iterator
        ListIterator<Integer> it = list.listIterator();

        // Verify forward iteration
        assertTrue(it.hasNext());
        assertEquals(0, it.nextIndex());
        assertEquals(Integer.valueOf(1), it.next());

        assertTrue(it.hasNext());
        assertEquals(1, it.nextIndex());
        assertEquals(Integer.valueOf(2), it.next());

        assertTrue(it.hasNext());
        assertEquals(2, it.nextIndex());
        assertEquals(Integer.valueOf(3), it.next());

        assertFalse(it.hasNext());
        assertEquals(3, it.nextIndex());

        // Modify the original list after the iterator was created
        list.add(4);

        // The iterator must not see the new element (snapshot semantics)
        assertFalse(it.hasNext());
        assertEquals(3, it.nextIndex());

        // Verify backward iteration from the end of the snapshot
        assertTrue(it.hasPrevious());
        assertEquals(2, it.previousIndex());
        assertEquals(Integer.valueOf(3), it.previous());

        assertTrue(it.hasPrevious());
        assertEquals(1, it.previousIndex());
        assertEquals(Integer.valueOf(2), it.previous());

        assertTrue(it.hasPrevious());
        assertEquals(0, it.previousIndex());
        assertEquals(Integer.valueOf(1), it.previous());

        assertFalse(it.hasPrevious());
        assertEquals(-1, it.previousIndex());
    }
}
