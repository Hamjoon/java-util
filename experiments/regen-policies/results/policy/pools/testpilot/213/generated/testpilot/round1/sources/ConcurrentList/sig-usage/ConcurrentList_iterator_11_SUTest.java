package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the snapshot behaviour and immutability of the iterator returned by
 * {@link ConcurrentList#iterator()}.
 */
public class ConcurrentList_iterator_11_SUTest {

    @Test
    public void testIterator() {
        // Arrange – create a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("A", "B", "C"));

        // Act – obtain an iterator, then mutate the list
        Iterator<String> snapshotIt = list.iterator();

        // Mutations after iterator creation must not be visible to the iterator
        list.add("D");          // add a new element
        list.remove("A");       // remove an existing element

        // Collect the elements returned by the iterator
        List<String> iterated = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            iterated.add(snapshotIt.next());
        }

        // Assert – iterator reflects the original state (snapshot)
        assertEquals("Iterator should return the snapshot taken at creation time",
                Arrays.asList("A", "B", "C"), iterated);

        // The iterator must now be exhausted
        assertFalse("Iterator should report no further elements", snapshotIt.hasNext());

        // Verify that the iterator does not support element removal
        Iterator<String> it2 = list.iterator();
        try {
            it2.remove();
            fail("Expected UnsupportedOperationException when calling remove() on iterator");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
