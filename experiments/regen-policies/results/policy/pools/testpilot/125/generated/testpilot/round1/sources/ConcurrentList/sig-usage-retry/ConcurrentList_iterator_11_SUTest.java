package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

public class ConcurrentList_iterator_11_SUTest {

    @Test
    public void testIterator() {
        // Prepare a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("A");
        list.add("B");
        list.add("C");

        // Obtain an iterator – this should capture a snapshot of the current state
        Iterator<String> snapshotIt = list.iterator();

        // Mutate the list after the iterator has been created
        list.add("D");
        list.remove("A");

        // Collect items returned by the snapshot iterator
        List<String> iterated = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            iterated.add(snapshotIt.next());
        }

        // The iterator must reflect the original contents, not the later modifications
        assertThat(iterated, Matchers.contains("A", "B", "C"));

        // Verify that the iterator supports remove() (it should remove the element from the list)
        Iterator<String> mutableIt = list.iterator();
        assertTrue(mutableIt.hasNext());
        String first = mutableIt.next(); // should be "B" because "A" was removed earlier
        assertEquals("B", first);

        // remove the element we just iterated over
        mutableIt.remove();

        // The list should no longer contain the removed element
        assertFalse(list.contains("B"));
        // The size should have decreased by one
        assertEquals(2, list.size());

        // The iterator should still be functional after a successful remove
        assertTrue(mutableIt.hasNext());
        String next = mutableIt.next();
        assertEquals("C", next);
    }
}
