package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class ConcurrentList_listIterator_24_STest {

    @Test
    public void testListIterator() {
        // Create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain a snapshot iterator
        ListIterator<String> it = list.listIterator();

        // Modify the list after the iterator has been created.
        // The iterator should not see this new element because it works on a snapshot.
        list.add("d");

        // Verify initial iterator state
        assertTrue(it.hasNext());
        assertEquals(-1, it.previousIndex());
        assertEquals(0, it.nextIndex());

        // Iterate forward through the original elements
        assertEquals("a", it.next());
        assertEquals(0, it.previousIndex());
        assertEquals(1, it.nextIndex());

        assertEquals("b", it.next());
        assertEquals(1, it.previousIndex());
        assertEquals(2, it.nextIndex());

        assertEquals("c", it.next());
        assertEquals(2, it.previousIndex());
        assertEquals(3, it.nextIndex());

        // The iterator should not see the element added after its creation
        assertFalse(it.hasNext());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // Traverse backwards to ensure previous() works correctly
        assertTrue(it.hasPrevious());
        assertEquals("c", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // The iterator returned by ConcurrentList is *modifiable*; remove() should succeed.
        // After calling remove(), the underlying list should no longer contain "c".
        it.remove();

        // Verify that the underlying list reflects the removal.
        assertEquals(3, list.size());               // original 4 elements, one removed
        assertFalse(list.contains("c"));            // "c" should be gone
        // The iterator's snapshot still contains "c", so calling next() now should
        // return "c" again (snapshot semantics). This behavior is implementation‑defined,
        // but we assert that no exception is thrown and the iterator can continue.
        assertEquals("c", it.next());
    }
}
