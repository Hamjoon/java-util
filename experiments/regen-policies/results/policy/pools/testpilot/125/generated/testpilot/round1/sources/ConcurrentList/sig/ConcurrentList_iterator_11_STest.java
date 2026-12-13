package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Tests the {@code iterator()} method of {@link ConcurrentList}.
 */
public class ConcurrentList_iterator_11_STest {

    @Test
    public void testIterator() {
        // Arrange – create a list with three elements.
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Act – obtain an iterator, then modify the list after the iterator is created.
        Iterator<String> it = list.iterator();
        list.add("d");                     // modification after iterator creation

        // Collect the elements returned by the iterator.
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Assert – the iterator should return the original three elements in order,
        // and must not be affected by the later addition.
        assertEquals("Iterator should have returned exactly three elements", 3, iterated.size());
        assertEquals("Iterator should preserve insertion order",
                Arrays.asList("a", "b", "c"), iterated);
    }
}
