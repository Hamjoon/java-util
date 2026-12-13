package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class ConcurrentList_iterator_11_SBTest {

    @Test
    public void testIterator() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Obtain an iterator – this should capture a snapshot of the current state
        Iterator<Integer> snapshotIt = list.iterator();

        // Mutate the list after the iterator has been created
        list.add(4);                     // add a new element
        list.remove(Integer.valueOf(2)); // remove an existing element

        // The snapshot iterator must reflect the state at the moment of creation (1,2,3)
        assertTrue(snapshotIt.hasNext());
        assertEquals(Integer.valueOf(1), snapshotIt.next());

        assertTrue(snapshotIt.hasNext());
        assertEquals(Integer.valueOf(2), snapshotIt.next());

        assertTrue(snapshotIt.hasNext());
        assertEquals(Integer.valueOf(3), snapshotIt.next());

        assertFalse(snapshotIt.hasNext());

        // Calling next() when no elements remain should throw NoSuchElementException
        try {
            snapshotIt.next();
            fail("Expected NoSuchElementException when iterating past the end");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }

        // A new iterator must reflect the current list contents (1,3,4)
        Iterator<Integer> currentIt = list.iterator();

        assertTrue(currentIt.hasNext());
        assertEquals(Integer.valueOf(1), currentIt.next());

        assertTrue(currentIt.hasNext());
        assertEquals(Integer.valueOf(3), currentIt.next());

        assertTrue(currentIt.hasNext());
        assertEquals(Integer.valueOf(4), currentIt.next());

        assertFalse(currentIt.hasNext());
    }
}
