package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ListIterator;

public class ConcurrentList_listIterator_24_SBUTest {

    @Test
    public void testListIterator() {
        // Create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(java.util.Arrays.asList("A", "B", "C"));

        // Obtain a snapshot list iterator
        ListIterator<String> iterator = list.listIterator();

        // Modify the original list after the iterator has been created
        list.add("D");

        // The iterator should reflect only the original snapshot (A, B, C)
        assertTrue(iterator.hasNext());
        assertEquals("A", iterator.next());
        assertEquals(1, iterator.nextIndex());
        assertEquals(0, iterator.previousIndex());

        assertTrue(iterator.hasNext());
        assertEquals("B", iterator.next());
        assertEquals(2, iterator.nextIndex());
        assertEquals(1, iterator.previousIndex());

        assertTrue(iterator.hasNext());
        assertEquals("C", iterator.next());
        assertFalse(iterator.hasNext());
        assertEquals(3, iterator.nextIndex());
        assertEquals(2, iterator.previousIndex());

        // Now test backward iteration
        assertTrue(iterator.hasPrevious());
        assertEquals("C", iterator.previous());
        assertEquals(2, iterator.nextIndex());
        assertEquals(1, iterator.previousIndex());

        assertTrue(iterator.hasPrevious());
        assertEquals("B", iterator.previous());
        assertEquals(1, iterator.nextIndex());
        assertEquals(0, iterator.previousIndex());

        assertTrue(iterator.hasPrevious());
        assertEquals("A", iterator.previous());
        assertEquals(0, iterator.nextIndex());
        assertEquals(-1, iterator.previousIndex());

        // The iterator should still see the snapshot elements after moving back to the start
        assertTrue(iterator.hasNext()); // at start after moving back to index 0
        // Move forward again to confirm snapshot consistency
        assertEquals("A", iterator.next());
        assertEquals("B", iterator.next());
        assertEquals("C", iterator.next());
        assertFalse(iterator.hasNext());
    }
}
