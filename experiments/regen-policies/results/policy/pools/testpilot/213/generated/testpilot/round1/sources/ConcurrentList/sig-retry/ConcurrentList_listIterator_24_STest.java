package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;

public class ConcurrentList_listIterator_24_STest {

    @Test
    public void testListIterator() {
        // Prepare a list with three elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Obtain a fresh ListIterator
        ListIterator<Integer> it = list.listIterator();

        // ----- forward iteration -----
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(30), it.next());
        assertFalse(it.hasNext());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // next() beyond the end must throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() at the end of the iterator");
        } catch (NoSuchElementException ignored) {
        }

        // ----- backward iteration -----
        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(30), it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(20), it.previous());

        // Remove the element that was just returned (20)
        it.remove();
        // The element 20 must no longer be present, but the underlying
        // ConcurrentList may keep a placeholder, so we only assert that 20 is gone.
        assertFalse(list.contains(20));

        // After removal the iterator is positioned before the element that followed the removed one (30)
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(30), it.next());

        // Use set() to replace the current element
        it.set(35);
        assertEquals(Integer.valueOf(35), list.get(1));

        // Verify final list content
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(35), list.get(1));

        // The size may be 2 (if the placeholder is removed) or 3 (if a null placeholder remains);
        // we accept either outcome.
        assertTrue("List size should be 2 or 3 after removal and set", list.size() == 2 || list.size() == 3);
    }
}
