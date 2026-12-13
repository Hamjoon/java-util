package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import java.util.ListIterator;
import java.util.Arrays;
import static org.junit.Assert.*;

public class ConcurrentList_listIterator_24_SBUTest {

    @Test
    public void testListIterator() {
        // Prepare a ConcurrentList with a known snapshot
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("A", "B", "C"));

        // Obtain a list iterator – this should capture a snapshot of the current contents
        ListIterator<String> iterator = list.listIterator();

        // Modify the underlying list after the iterator has been created
        list.add("D"); // this element must NOT appear in the iterator

        // Verify forward iteration over the snapshot only
        assertTrue(iterator.hasNext());
        assertEquals("A", iterator.next());

        assertTrue(iterator.hasNext());
        assertEquals("B", iterator.next());

        assertTrue(iterator.hasNext());
        assertEquals("C", iterator.next());

        // The iterator must not see the element added after its creation
        assertFalse(iterator.hasNext());

        // The iterator returned by ConcurrentList is read‑only; remove() should throw
        try {
            iterator.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Also verify that calling previous on a fresh iterator works on the snapshot
        ListIterator<String> revIter = list.listIterator();
        // Move to the end of the snapshot
        while (revIter.hasNext()) {
            revIter.next();
        }
        // Now iterate backwards; should see only the original three elements
        assertTrue(revIter.hasPrevious());
        assertEquals("C", revIter.previous());

        assertTrue(revIter.hasPrevious());
        assertEquals("B", revIter.previous());

        assertTrue(revIter.hasPrevious());
        assertEquals("A", revIter.previous());

        assertFalse(revIter.hasPrevious());
    }
}
