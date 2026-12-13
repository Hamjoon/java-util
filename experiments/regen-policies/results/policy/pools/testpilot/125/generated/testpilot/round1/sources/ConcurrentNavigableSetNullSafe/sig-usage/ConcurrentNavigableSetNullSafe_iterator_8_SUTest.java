package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafe_iterator_8_SUTest {

    @Test
    public void testIterator() {
        // Arrange – create a set and populate it with out‑of‑order elements
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("c");
        set.add("a");
        set.add("b");

        // Act – obtain an iterator and walk through the elements
        Iterator<String> iterator = set.iterator();
        List<String> actual = new ArrayList<>();
        while (iterator.hasNext()) {
            actual.add(iterator.next());
        }

        // Assert – the iterator must return the elements in natural (sorted) order
        List<String> expected = Arrays.asList("a", "b", "c");
        assertEquals("Iterator should return elements in sorted order", expected, actual);

        // Additional contract check – the iterator is read‑only; remove() must fail
        iterator = set.iterator();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        iterator.next(); // advance once
        try {
            iterator.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected behaviour
        }
    }
}
