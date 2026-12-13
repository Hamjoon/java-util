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

        // Obtain a forward iterator – this should capture a snapshot of the current contents
        ListIterator<String> forwardIter = list.listIterator();

        // Also obtain a second iterator that will be used for reverse traversal.
        // It must be created *before* any further modifications so that its snapshot
        // does not contain the element added later.
        ListIterator<String> revIter = list.listIterator();

        // Modify the underlying list after the iterators have been created
        list.add("D"); // this element must NOT appear in either iterator's snapshot

        // Verify forward iteration over the snapshot only
        assertTrue(forwardIter.hasNext());
        assertEquals("A", forwardIter.next());

        assertTrue(forwardIter.hasNext());
        assertEquals("B", forwardIter.next());

        assertTrue(forwardIter.hasNext());
        assertEquals("C", forwardIter.next());

        // The iterator must not see the element added after its creation
        assertFalse(forwardIter.hasNext());

        // The iterator returned by ConcurrentList supports remove() – it should remove the
        // last element returned (\"C\") from the underlying list.
        forwardIter.remove();

        // Verify that the underlying list no longer contains \"C\" but still contains the
        // element added after iterator creation (\"D\").
        assertFalse(list.contains("C"));
        assertTrue(list.contains("D"));
        assertEquals(3, list.size()); // A, B, D

        // -----------------------------------------------------------------
        // Verify reverse iteration on the snapshot captured by revIter.
        // Move revIter to the end of its snapshot (which does NOT include \"D\").
        while (revIter.hasNext()) {
            revIter.next();
        }

        // Now iterate backwards; should see only the original three elements (A, B, C)
        // because revIter's snapshot was taken before \"D\" was added.
        assertTrue(revIter.hasPrevious());
        assertEquals("C", revIter.previous());

        assertTrue(revIter.hasPrevious());
        assertEquals("B", revIter.previous());

        assertTrue(revIter.hasPrevious());
        assertEquals("A", revIter.previous());

        assertFalse(revIter.hasPrevious());
    }
}
