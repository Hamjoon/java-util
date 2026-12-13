package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

/**
 * Tests for {@link ConcurrentList#listIterator()}.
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

        // Mutate the original list after the iterator has been created.
        list.add(4);
        list.remove(Integer.valueOf(2));

        // The iterator should reflect the current state of the list
        // (the implementation of ConcurrentList provides a weakly‑consistent iterator).
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(0, it.previousIndex()); // after first next(), previousIndex should be 0
        assertEquals(1, it.nextIndex());    // nextIndex should point to the next element

        assertTrue(it.hasNext());
        // element 2 was removed, so the next element is 3
        assertEquals(Integer.valueOf(3), it.next());

        assertTrue(it.hasNext());
        // element 4 was added after iterator creation and is visible
        assertEquals(Integer.valueOf(4), it.next());

        // No more elements in the iterator.
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // Move backwards and verify the elements.
        assertEquals(Integer.valueOf(4), it.previous()); // back to 4
        assertEquals(Integer.valueOf(3), it.previous()); // back to 3
        assertEquals(Integer.valueOf(1), it.previous()); // back to 1
        assertFalse(it.hasPrevious());

        // Verify indices after moving back to the start.
        assertEquals(-1, it.previousIndex());
        assertEquals(0, it.nextIndex());

        // Verify that a new iterator sees the updated list (including 4 and without 2).
        ListIterator<Integer> it2 = list.listIterator();
        assertTrue(it2.hasNext());
        assertEquals(Integer.valueOf(1), it2.next());
        assertEquals(Integer.valueOf(3), it2.next()); // 2 was removed
        assertEquals(Integer.valueOf(4), it2.next());
        assertFalse(it2.hasNext());

        // Verify iterator on an empty list.
        ConcurrentList<String> empty = new ConcurrentList<>();
        ListIterator<String> emptyIt = empty.listIterator();
        assertFalse(emptyIt.hasNext());
        assertFalse(emptyIt.hasPrevious());
        assertEquals(-1, emptyIt.previousIndex());
        assertEquals(0, emptyIt.nextIndex());
    }
}
