package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class ConcurrentList_iterator_11_SBTest {

    @Test
    public void testIterator() {
        // Create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain an iterator – this should be a snapshot of the current state
        Iterator<String> snapshotIt = list.iterator();

        // Mutate the original list after the iterator has been created
        list.add("d");      // add a new element
        list.remove("a");   // remove an existing element

        // The iterator must still see the original three elements (a, b, c)
        assertTrue(snapshotIt.hasNext());
        assertEquals("a", snapshotIt.next());
        assertEquals("b", snapshotIt.next());
        assertEquals("c", snapshotIt.next());
        assertFalse(snapshotIt.hasNext());

        // Advancing past the end must throw NoSuchElementException
        try {
            snapshotIt.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) {
            // expected
        }

        // Verify that the underlying list reflects the mutations
        assertEquals(3, list.size()); // now contains b, c, d
        assertThat(list, Matchers.containsInAnyOrder("b", "c", "d"));

        // Verify that calling remove() on the iterator only affects the snapshot,
        // not the original list
        Iterator<String> it2 = list.iterator();
        assertEquals("b", it2.next());
        it2.remove(); // removes from the snapshot copy
        // Original list must remain unchanged
        assertEquals(3, list.size());
        assertThat(list, Matchers.containsInAnyOrder("b", "c", "d"));
    }
}
