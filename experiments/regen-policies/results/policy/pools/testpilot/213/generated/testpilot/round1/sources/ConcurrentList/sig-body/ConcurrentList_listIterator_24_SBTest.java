package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class ConcurrentList_listIterator_24_SBTest {

    @Test
    public void testListIterator() {
        // create a ConcurrentList and populate it
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.add("a");
        cl.add("b");
        cl.add("c");

        // obtain a snapshot iterator
        ListIterator<String> it = cl.listIterator();

        // iterator should start at the beginning
        assertTrue(it.hasNext());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // first element
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        // modify the underlying list after the iterator was created
        cl.add("d");      // now list = [a,b,c,d]
        cl.remove("b");  // now list = [a,c,d]

        // iterator must still reflect the original snapshot [a,b,c]
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        // walk backwards using previous()
        assertTrue(it.hasPrevious());
        assertEquals(2, it.previousIndex()); // cursor is after "c"
        assertEquals("c", it.previous());
        assertEquals("b", it.previous());
        assertEquals("a", it.previous());
        assertFalse(it.hasPrevious());

        // obtain a new iterator after the modifications (snapshot = [a,c,d])
        it = cl.listIterator();

        // test remove() on the snapshot iterator does NOT affect the original list
        assertEquals("a", it.next());
        it.remove();                     // removes "a" from the snapshot only
        assertEquals(3, cl.size());      // original list still has 3 elements: [a,c,d]
        assertTrue(cl.contains("a"));    // "a" is still present in the original list

        // after remove, the iterator should now point to the element that followed the removed one
        assertEquals("c", it.next());

        // test add() on the snapshot iterator does NOT affect the original list
        it.add("x");                      // inserts "x" into the snapshot after "c"
        assertEquals("x", it.previous()); // the element just added is returned by previous()
        assertFalse(cl.contains("x"));   // original list unchanged
        assertEquals(3, cl.size());       // still the original size
    }
}
