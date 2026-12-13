package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code iterator()} method of {@link ConcurrentList}.
 * The iterator should iterate over a snapshot of the list taken at the moment
 * the iterator is created. Subsequent modifications to the list must not affect
 * the elements returned by the iterator, and the iterator must not support
 * {@code remove()}.
 */
public class ConcurrentList_iterator_11_STest {

    @Test
    public void testIterator() {
        // Arrange: create a list and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Act: obtain an iterator, then modify the list
        Iterator<Integer> iterator = list.iterator();

        // Mutate the list after the iterator has been created
        list.add(4);          // new element should NOT appear in the iterator
        list.remove(Integer.valueOf(2)); // removal should NOT affect the iterator

        // Collect elements returned by the iterator
        List<Integer> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // Assert: iterator reflects the original snapshot [1,2,3]
        assertEquals("Iterator should return the original snapshot of the list",
                     List.of(1, 2, 3), iterated);

        // Assert: iterator does not support remove()
        iterator = list.iterator(); // fresh iterator for this check
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        iterator.next(); // advance once
        try {
            iterator.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
