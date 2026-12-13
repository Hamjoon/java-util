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

        // Verify that the iterator is read‑only (remove() should throw UnsupportedOperationException)
        Iterator<String> readOnlyIt = list.iterator();
        assertTrue(readOnlyIt.hasNext());
        readOnlyIt.next(); // advance once
        try {
            readOnlyIt.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
